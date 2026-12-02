package org.siepmann.intelbrasdevices.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.siepmann.intelbrasdevices.data.local.DeviceDao
import org.siepmann.intelbrasdevices.data.local.DeviceEntity
import org.siepmann.intelbrasdevices.data.remote.DeviceApi
import org.siepmann.intelbrasdevices.data.remote.safeApiCall
import org.siepmann.intelbrasdevices.domain.Device
import org.siepmann.intelbrasdevices.domain.DeviceDraft
import org.siepmann.intelbrasdevices.domain.DeviceError
import org.siepmann.intelbrasdevices.domain.DeviceField
import org.siepmann.intelbrasdevices.domain.DeviceFilter
import org.siepmann.intelbrasdevices.domain.DeviceRepository
import org.siepmann.intelbrasdevices.domain.DeviceType

class LocalFirstDeviceRepository(
    private val api: DeviceApi,
    private val dao: DeviceDao,
) : DeviceRepository {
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
        safeApiCall {
            coroutineScope {
                val alarms = async { api.alarms() }
                val videos = async { api.videos() }
                val snapshot = alarms.await().map { it.toEntity() } + videos.await().map { it.toEntity() }
                dao.replaceServerSnapshot(snapshot)
            }
        }

    override suspend fun create(draft: DeviceDraft) {
        val entity =
            remoteWrite(draft.type) {
                when (draft) {
                    is DeviceDraft.Alarm -> api.createAlarm(draft.toBody()).toEntity()
                    is DeviceDraft.Video -> api.createVideo(draft.toBody()).toEntity()
                }
            }
        dao.upsert(entity)
    }

    override suspend fun update(
        id: String,
        draft: DeviceDraft,
    ) {
        val entity =
            remoteWrite(draft.type) {
                when (draft) {
                    is DeviceDraft.Alarm -> api.updateAlarm(id, draft.toBody()).toEntity()
                    is DeviceDraft.Video -> api.updateVideo(id, draft.toBody()).toEntity()
                }
            }
        dao.upsert(entity)
    }

    override suspend fun delete(
        id: String,
        type: DeviceType,
    ) {
        try {
            safeApiCall {
                when (type) {
                    DeviceType.ALARM -> api.deleteAlarm(id)
                    DeviceType.VIDEO -> api.deleteVideo(id)
                }
            }
        } catch (_: DeviceError.NotFound) {
            // Já removido no servidor: só falta limpar o banco local.
        }
        dao.delete(id)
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
}
