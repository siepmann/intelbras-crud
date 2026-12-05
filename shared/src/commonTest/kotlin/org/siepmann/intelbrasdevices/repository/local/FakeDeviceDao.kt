package org.siepmann.intelbrasdevices.repository.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState

/** DAO em memória; o SQL real é coberto pelos testes de integração do Room. */
class FakeDeviceDao(
    initial: List<DeviceEntity> = emptyList(),
) : DeviceDao {
    private val state = MutableStateFlow(initial)
    val devices: List<DeviceEntity> get() = state.value

    override fun observeAll(): Flow<List<DeviceEntity>> = state

    override fun observeFiltered(
        query: String,
        type: DeviceType?,
        onlyFavorites: Boolean,
    ): Flow<List<DeviceEntity>> =
        state.map { list ->
            list.filter {
                it.name.contains(query, ignoreCase = true) &&
                    (type == null || it.type == type) &&
                    (!onlyFavorites || it.isFavorite)
            }
        }

    override fun observeById(id: String): Flow<DeviceEntity?> = state.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun upsertFromServer(
        id: String,
        type: DeviceType,
        name: String,
        macAddress: String?,
        serial: String?,
        username: String?,
        password: String,
    ) {
        val current = state.value.firstOrNull { it.id == id }
        if (current != null && current.syncState != SyncState.SYNCED) return
        val updated = DeviceEntity(id, type, name, macAddress, serial, username, password, current?.isFavorite ?: false)
        state.value = state.value.filterNot { it.id == id } + updated
    }

    override suspend fun deleteAllExcept(keepIds: List<String>) {
        state.value = state.value.filter { it.id in keepIds || it.syncState != SyncState.SYNCED }
    }

    override suspend fun deleteAll() {
        state.value = state.value.filter { it.syncState != SyncState.SYNCED }
    }

    override suspend fun findById(id: String): DeviceEntity? = state.value.firstOrNull { it.id == id }

    override suspend fun insert(entity: DeviceEntity) {
        state.value = state.value.filterNot { it.id == entity.id } + entity
    }

    override suspend fun updateLocal(
        id: String,
        name: String,
        macAddress: String?,
        serial: String?,
        username: String?,
        password: String,
    ) {
        state.value =
            state.value.map {
                if (it.id ==
                    id
                ) {
                    it.copy(
                        name = name,
                        macAddress = macAddress,
                        serial = serial,
                        username = username,
                        password = password,
                        syncState = SyncState.PENDING,
                    )
                } else {
                    it
                }
            }
    }

    override suspend fun setSyncState(
        id: String,
        state: SyncState,
    ) {
        this.state.value = this.state.value.map { if (it.id == id) it.copy(syncState = state) else it }
    }

    override suspend fun delete(id: String) {
        state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun setFavorite(
        id: String,
        favorite: Boolean,
    ) {
        state.value = state.value.map { if (it.id == id) it.copy(isFavorite = favorite) else it }
    }
}
