package org.siepmann.intelbrasdevices.repository.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePendingOperationDao : PendingOperationDao {
    private val state = MutableStateFlow<List<PendingOperationEntity>>(emptyList())
    private var nextId = 1L
    val operations: List<PendingOperationEntity> get() = state.value

    override suspend fun insert(operation: PendingOperationEntity): Long {
        val saved = operation.copy(id = nextId++)
        state.value = state.value + saved
        return saved.id
    }

    override suspend fun getAll(): List<PendingOperationEntity> = state.value

    override fun observeAll(): Flow<List<PendingOperationEntity>> = state

    override suspend fun findByDevice(deviceId: String): List<PendingOperationEntity> =
        state.value.filter { it.deviceId == deviceId }

    override suspend fun incrementAttempts(id: Long) = update(id) { it.copy(attempts = it.attempts + 1) }

    override suspend fun setFailure(
        id: Long,
        failure: OperationFailure,
    ) = update(id) { it.copy(failure = failure) }

    override suspend fun resetFailure(deviceId: String) {
        state.value = state.value.map { if (it.deviceId == deviceId) it.copy(failure = null, attempts = 0) else it }
    }

    override suspend fun deleteById(id: Long) {
        state.value = state.value.filterNot { it.id == id }
    }

    private fun update(
        id: Long,
        change: (PendingOperationEntity) -> PendingOperationEntity,
    ) {
        state.value = state.value.map { if (it.id == id) change(it) else it }
    }

    override suspend fun deleteByDevice(deviceId: String) {
        state.value = state.value.filterNot { it.deviceId == deviceId }
    }
}
