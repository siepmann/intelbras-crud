package org.siepmann.intelbrasdevices.data.local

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

    override suspend fun deleteByDevice(deviceId: String) {
        state.value = state.value.filterNot { it.deviceId == deviceId }
    }
}
