package org.siepmann.intelbrasdevices.repository

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceField
import org.siepmann.intelbrasdevices.models.DeviceFilter
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.DeviceValidator
import org.siepmann.intelbrasdevices.repository.local.DeviceDao
import org.siepmann.intelbrasdevices.repository.local.DeviceEntity
import org.siepmann.intelbrasdevices.repository.remote.DeviceApi
import org.siepmann.intelbrasdevices.repository.remote.safeApiCall
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class LocalFirstDeviceRepository(
    private val api: DeviceApi,
    private val dao: DeviceDao,
    private val queue: PendingOperationQueue,
    private val idGenerator: () -> String = { Uuid.random().toString() },
) : DeviceRepository {
    private val refreshMutex = Mutex()

    override fun observeDevices(
        query: String,
        filter: DeviceFilter,
    ): Flow<List<Device>> {
        val type =
            when (filter) {
                DeviceFilter.VIDEO -> DeviceType.VIDEO
                DeviceFilter.ALARM -> DeviceType.ALARM
                DeviceFilter.ALL, DeviceFilter.FAVORITES -> null
            }
        return dao
            .observeFiltered(query.trim(), type, onlyFavorites = filter == DeviceFilter.FAVORITES)
            .map { list -> list.map { it.toDomain() } }
    }

    override fun observeDevice(id: String): Flow<Device?> = dao.observeById(id).map { it?.toDomain() }

    override suspend fun refresh() =
        refreshMutex.withLock {
            safeApiCall {
                coroutineScope {
                    val alarms = async { api.alarms() }
                    val videos = async { api.videos() }
                    val snapshot = alarms.await().map { it.toEntity() } + videos.await().map { it.toEntity() }
                    // Dispositivos removidos offline ainda existem no servidor até a fila ser enviada.
                    val removedOffline = queue.pendingDeleteIds()
                    dao.replaceServerSnapshot(snapshot.filterNot { it.id in removedOffline })
                }
            }
        }

    override suspend fun create(draft: DeviceDraft): WriteOutcome = createNormalized(DeviceValidator.normalize(draft))

    private suspend fun createNormalized(draft: DeviceDraft): WriteOutcome =
        try {
            val entity =
                remoteWrite(draft.type) {
                    when (draft) {
                        is DeviceDraft.Alarm -> api.createAlarm(draft.toBody()).toEntity()
                        is DeviceDraft.Video -> api.createVideo(draft.toBody()).toEntity()
                    }
                }
            dao.upsert(entity)
            WriteOutcome.SYNCED
        } catch (_: DeviceError.Network) {
            // Cria com id local; ao sincronizar, o id do servidor o substitui. Fila primeiro: uma operação
            // sem linha é descartável, uma linha pendente sem operação ficaria presa para sempre.
            val id = LOCAL_ID_PREFIX + idGenerator()
            queue.atomically {
                queue.enqueueCreate(id, draft.type)
                dao.insert(draft.toLocalEntity(id))
            }
            queue.requestSend()
            WriteOutcome.QUEUED
        }

    override suspend fun update(
        id: String,
        draft: DeviceDraft,
    ): WriteOutcome = updateNormalized(id, DeviceValidator.normalize(draft))

    private suspend fun updateNormalized(
        id: String,
        draft: DeviceDraft,
    ): WriteOutcome {
        if (!queue.hasPending(id)) {
            try {
                val entity =
                    remoteWrite(draft.type) {
                        when (draft) {
                            is DeviceDraft.Alarm -> api.updateAlarm(id, draft.toBody()).toEntity()
                            is DeviceDraft.Video -> api.updateVideo(id, draft.toBody()).toEntity()
                        }
                    }
                dao.upsert(entity)
                return WriteOutcome.SYNCED
            } catch (_: DeviceError.Network) {
                // Segue para a fila.
            }
        }
        val local = draft.toLocalEntity(id)
        queue.atomically {
            queue.enqueueUpdate(id, draft.type)
            dao.updateLocal(id, local.name, local.macAddress, local.serial, local.username, local.password)
        }
        queue.requestSend()
        return WriteOutcome.QUEUED
    }

    override suspend fun delete(
        id: String,
        type: DeviceType,
    ): WriteOutcome {
        // Com operação pendente o servidor ainda não conhece o estado atual: segue a ordem da fila.
        if (!queue.hasPending(id)) {
            try {
                safeApiCall {
                    when (type) {
                        DeviceType.ALARM -> api.deleteAlarm(id)
                        DeviceType.VIDEO -> api.deleteVideo(id)
                    }
                }
                dao.delete(id)
                return WriteOutcome.SYNCED
            } catch (_: DeviceError.Network) {
                // Segue para a fila.
            }
        }
        val needsSync =
            queue.atomically {
                queue.enqueueDelete(id, type).also { dao.delete(id) }
            }
        if (needsSync) queue.requestSend()
        return if (needsSync) WriteOutcome.QUEUED else WriteOutcome.SYNCED
    }

    override suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    ) = dao.setFavorite(id, favorite)

    private suspend fun <T> remoteWrite(
        type: DeviceType,
        block: suspend () -> T,
    ): T =
        try {
            safeApiCall(block)
        } catch (_: DeviceError.Conflict) {
            throw DeviceError.Conflict(if (type == DeviceType.ALARM) DeviceField.MAC_ADDRESS else DeviceField.SERIAL)
        }

    // `upsertFromServer` preserva `is_favorite`, então serve também para edição.
    private suspend fun DeviceDao.upsert(entity: DeviceEntity) =
        upsertFromServer(
            entity.id,
            entity.type,
            entity.name,
            entity.macAddress,
            entity.serial,
            entity.username,
            entity.password,
        )

    private companion object {
        const val LOCAL_ID_PREFIX = "local-"
    }
}
