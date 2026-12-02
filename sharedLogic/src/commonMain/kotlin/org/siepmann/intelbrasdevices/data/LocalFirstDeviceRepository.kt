package org.siepmann.intelbrasdevices.data

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.siepmann.intelbrasdevices.data.local.DeviceDao
import org.siepmann.intelbrasdevices.data.remote.DeviceApi
import org.siepmann.intelbrasdevices.data.remote.safeApiCall
import org.siepmann.intelbrasdevices.domain.Device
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
}
