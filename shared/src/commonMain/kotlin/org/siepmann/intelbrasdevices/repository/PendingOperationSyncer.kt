package org.siepmann.intelbrasdevices.repository

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.withIndex
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState
import org.siepmann.intelbrasdevices.repository.local.*
import org.siepmann.intelbrasdevices.repository.remote.DeviceApi
import org.siepmann.intelbrasdevices.repository.remote.safeApiCall

/**
 * Envia a fila em ordem. Sem rede (ou token recusado) a rodada para e nada é perdido. Erros inesperados
 * são repetidos até [MAX_ATTEMPTS]; conflito (409) e as demais recusas viram falha visível, que só sai
 * por [retry] ou [discard].
 */
class PendingOperationSyncer(
    private val api: DeviceApi,
    private val devices: DeviceDao,
    private val operations: PendingOperationDao,
    private val queue: PendingOperationQueue,
    private val monitor: ConnectivityMonitor,
    private val repository: DeviceRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : OfflineSync {
    private val mutex = Mutex()
    private var job: Job? = null
    private val reconnections = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private enum class Step { DONE, FAILED, SKIPPED, STOP }

    override fun start() {
        if (job?.isActive == true) return
        job =
            scope.launch {
                val online = MutableStateFlow(false)
                // Escritas enfileiradas com rede (item que já tinha pendência, correção de falha) saem na hora.
                launch { queue.sendRequests.collect { if (online.value) syncNow() } }
                monitor.isOnline
                    .distinctUntilChanged()
                    .onEach { online.value = it }
                    .withIndex()
                    .filter { it.value }
                    .collect { (index, _) ->
                        syncNow()
                        // O índice 0 é o estado encontrado ao iniciar, não um retorno da conexão.
                        if (index > 0) reconnections.tryEmit(Unit)
                    }
            }
    }

    override fun observeSummary(): Flow<SyncSummary> =
        operations.observeAll().map { all ->
            SyncSummary(pending = all.count { it.failure == null }, failed = all.count { it.failure != null })
        }

    override fun observeReconnections(): Flow<Unit> = reconnections

    override suspend fun syncNow(): SyncReport =
        mutex.withLock {
            var synced = 0
            var failed = 0
            for (operation in operations.getAll().filter { it.failure == null }) {
                val step = execute(operation)
                if (step == Step.DONE) synced++
                if (step == Step.FAILED) failed++
                if (step == Step.STOP) break
            }
            // O servidor pode ter mudado e remoções descartadas precisam voltar à lista.
            if (synced + failed > 0) refreshQuietly()
            SyncReport(synced, failed)
        }

    override suspend fun retry(deviceId: String) {
        operations.resetFailure(deviceId)
        devices.setSyncState(deviceId, SyncState.PENDING)
        syncNow()
    }

    override suspend fun discard(deviceId: String) {
        val discarded = operations.findByDevice(deviceId)
        operations.deleteByDevice(deviceId)
        if (discarded.any { it.kind == OperationKind.CREATE }) {
            devices.delete(deviceId)
        } else {
            // A linha volta a aceitar os dados do servidor no refresh.
            devices.setSyncState(deviceId, SyncState.SYNCED)
            refreshQuietly()
        }
    }

    private suspend fun execute(operation: PendingOperationEntity): Step =
        try {
            when (operation.kind) {
                OperationKind.CREATE -> pushWrite(operation) { create(it) }
                OperationKind.UPDATE -> pushWrite(operation) { update(operation.deviceId, it) }
                OperationKind.DELETE -> pushDelete(operation)
            }
        } catch (_: DeviceError.Network) {
            Step.STOP
        } catch (_: DeviceError.Timeout) {
            Step.STOP
        } catch (_: DeviceError.Unauthorized) {
            Step.STOP
        } catch (_: DeviceError.Conflict) {
            fail(operation, OperationFailure.CONFLICT)
        } catch (_: DeviceError.NotFound) {
            if (operation.kind ==
                OperationKind.DELETE
            ) {
                finish(operation)
            } else {
                fail(operation, OperationFailure.REJECTED)
            }
        } catch (_: DeviceError) {
            retryOrFail(operation)
        }

    private suspend fun pushWrite(
        operation: PendingOperationEntity,
        send: suspend (DeviceDraft) -> DeviceEntity,
    ): Step {
        val sent = queue.atomically { devices.findById(operation.deviceId) } ?: return skip(operation)
        val server = safeApiCall { send(sent.toDraft()) }
        return queue.atomically { reconcile(operation, sent, server) }
    }

    /** O usuário pode ter mexido no dispositivo enquanto a chamada estava no ar. */
    private suspend fun reconcile(
        operation: PendingOperationEntity,
        sent: DeviceEntity,
        server: DeviceEntity,
    ): Step {
        val current = devices.findById(sent.id)
        when {
            current == null ->
                if (operation.kind == OperationKind.CREATE) {
                    queue.enqueueDelete(server.id, sent.type)
                    queue.requestSend()
                }
            current.sameContentAs(sent) -> devices.replaceKeepingFavorite(sent.id, server)
            // Editado durante o envio: a própria operação continua na fila e leva os dados novos.
            operation.kind == OperationKind.UPDATE -> return Step.SKIPPED
            else -> {
                devices.replaceKeepingFavorite(sent.id, current.copy(id = server.id))
                queue.enqueueUpdate(server.id, sent.type)
                queue.requestSend()
            }
        }
        return finish(operation)
    }

    private suspend fun pushDelete(operation: PendingOperationEntity): Step {
        safeApiCall {
            when (operation.deviceType) {
                DeviceType.ALARM -> api.deleteAlarm(operation.deviceId)
                DeviceType.VIDEO -> api.deleteVideo(operation.deviceId)
            }
        }
        return finish(operation)
    }

    private suspend fun create(draft: DeviceDraft): DeviceEntity =
        when (draft) {
            is DeviceDraft.Alarm -> api.createAlarm(draft.toBody()).toEntity()
            is DeviceDraft.Video -> api.createVideo(draft.toBody()).toEntity()
        }

    private suspend fun update(
        id: String,
        draft: DeviceDraft,
    ): DeviceEntity =
        when (draft) {
            is DeviceDraft.Alarm -> api.updateAlarm(id, draft.toBody()).toEntity()
            is DeviceDraft.Video -> api.updateVideo(id, draft.toBody()).toEntity()
        }

    private suspend fun finish(operation: PendingOperationEntity): Step {
        operations.deleteById(operation.id)
        return Step.DONE
    }

    /** Operação sem a linha que a originou (descartada no meio do caminho): não há o que enviar. */
    private suspend fun skip(operation: PendingOperationEntity): Step {
        operations.deleteById(operation.id)
        return Step.SKIPPED
    }

    private suspend fun retryOrFail(operation: PendingOperationEntity): Step {
        if (operation.attempts + 1 < MAX_ATTEMPTS) {
            operations.incrementAttempts(operation.id)
            return Step.SKIPPED
        }
        return fail(operation, OperationFailure.REJECTED)
    }

    private suspend fun fail(
        operation: PendingOperationEntity,
        reason: OperationFailure,
    ): Step {
        if (operation.kind == OperationKind.DELETE) {
            // O dispositivo já saiu da lista; descartar a remoção o traz de volta no refresh.
            operations.deleteById(operation.id)
        } else {
            operations.setFailure(operation.id, reason)
            devices.setSyncState(operation.deviceId, SyncState.FAILED)
        }
        return Step.FAILED
    }

    private suspend fun refreshQuietly() {
        try {
            repository.refresh()
        } catch (_: DeviceError) {
            // Sem rede ou token inválido: a próxima abertura ou reconexão atualiza.
        }
    }

    private fun DeviceEntity.sameContentAs(other: DeviceEntity) =
        name == other.name &&
            macAddress == other.macAddress &&
            serial == other.serial &&
            username == other.username &&
            password == other.password

    companion object {
        const val MAX_ATTEMPTS = 3
    }
}
