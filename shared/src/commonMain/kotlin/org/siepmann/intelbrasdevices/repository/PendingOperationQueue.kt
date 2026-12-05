package org.siepmann.intelbrasdevices.repository

import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.repository.local.OperationKind
import org.siepmann.intelbrasdevices.repository.local.PendingOperationDao
import org.siepmann.intelbrasdevices.repository.local.PendingOperationEntity
import kotlin.time.Clock

/**
 * Fila de escritas feitas offline. Mantém no máximo uma operação por dispositivo:
 * - editar algo já enfileirado (criação ou edição) não cria outra, pois os dados vêm da linha local
 *   (se estava com falha, só volta a ser tentada);
 * - remover algo que nunca chegou ao servidor cancela tudo;
 * - remover um dispositivo com edição pendente troca a edição pela remoção.
 */
class PendingOperationQueue(
    private val dao: PendingOperationDao,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    suspend fun hasPending(deviceId: String): Boolean = dao.findByDevice(deviceId).isNotEmpty()

    suspend fun enqueueCreate(
        deviceId: String,
        type: DeviceType,
    ) = insert(deviceId, type, OperationKind.CREATE)

    suspend fun enqueueUpdate(
        deviceId: String,
        type: DeviceType,
    ) {
        val existing = dao.findByDevice(deviceId)
        when {
            existing.isEmpty() -> insert(deviceId, type, OperationKind.UPDATE)
            // Editar depois de uma falha é a correção do usuário: volta para a fila.
            existing.any { it.failure != null } -> dao.resetFailure(deviceId)
        }
    }

    /** Devolve `false` quando a remoção cancelou uma criação pendente e não há nada a enviar. */
    suspend fun enqueueDelete(
        deviceId: String,
        type: DeviceType,
    ): Boolean {
        val existing = dao.findByDevice(deviceId)
        dao.deleteByDevice(deviceId)
        if (existing.any { it.kind == OperationKind.CREATE }) return false
        insert(deviceId, type, OperationKind.DELETE)
        return true
    }

    suspend fun pendingDeleteIds(): Set<String> =
        dao
            .getAll()
            .filter { it.kind == OperationKind.DELETE }
            .map { it.deviceId }
            .toSet()

    private suspend fun insert(
        deviceId: String,
        type: DeviceType,
        kind: OperationKind,
    ) {
        dao.insert(PendingOperationEntity(deviceId = deviceId, deviceType = type, kind = kind, createdAt = now()))
    }
}
