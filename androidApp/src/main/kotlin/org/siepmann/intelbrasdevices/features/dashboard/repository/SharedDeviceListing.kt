package org.siepmann.intelbrasdevices.features.dashboard.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.SyncSummaryModel
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceFilter
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.DeviceValidator
import org.siepmann.intelbrasdevices.models.SyncState
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.OfflineSync
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.components.DeviceSyncState

/** Adapta o `DeviceRepository` e o `OfflineSync` do módulo compartilhado para os modelos da UI. */
class SharedDeviceListing(
    private val repository: DeviceRepository,
    private val offlineSync: OfflineSync,
) : DeviceListing {
    override fun observeDevices(
        query: String,
        filter: DeviceFilterOption,
    ): Flow<List<DeviceRowModel>> =
        repository.observeDevices(query, filter.shared).map { devices -> devices.map(::makeRow) }

    override suspend fun refresh() = repository.refresh()

    override suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    ) = repository.setFavorite(id, isFavorite)

    override suspend fun delete(
        id: String,
        kind: DeviceKind,
    ): WriteOutcome = repository.delete(id, if (kind == DeviceKind.Alarm) DeviceType.ALARM else DeviceType.VIDEO)

    /** Total de dispositivos salvos, sem busca nem filtro. */
    override fun observeTotalCount(): Flow<Int> = repository.observeDevices("", DeviceFilter.ALL).map { it.size }

    override fun observeSyncSummary(): Flow<SyncSummaryModel> =
        offlineSync.observeSummary().map { SyncSummaryModel(it.pending, it.failed) }

    override fun observeReconnections(): Flow<Unit> = offlineSync.observeReconnections()

    override suspend fun retrySync(id: String) = offlineSync.retry(id)

    override suspend fun discardChanges(id: String) = offlineSync.discard(id)

    private fun makeRow(device: Device): DeviceRowModel =
        when (device) {
            is Device.Alarm ->
                DeviceRowModel(
                    id = device.id,
                    name = device.name,
                    subtitle = DeviceValidator.formatMac(device.macAddress),
                    kind = DeviceKind.Alarm,
                    isFavorite = device.isFavorite,
                    syncState = device.syncState.model,
                )
            is Device.Video ->
                DeviceRowModel(
                    id = device.id,
                    name = device.name,
                    subtitle = device.serial,
                    kind = DeviceKind.Video,
                    isFavorite = device.isFavorite,
                    syncState = device.syncState.model,
                )
        }
}

private val SyncState.model: DeviceSyncState
    get() =
        when (this) {
            SyncState.SYNCED -> DeviceSyncState.Synced
            SyncState.PENDING -> DeviceSyncState.Pending
            SyncState.FAILED -> DeviceSyncState.Failed
        }

private val DeviceFilterOption.shared: DeviceFilter
    get() =
        when (this) {
            DeviceFilterOption.All -> DeviceFilter.ALL
            DeviceFilterOption.Favorites -> DeviceFilter.FAVORITES
            DeviceFilterOption.Video -> DeviceFilter.VIDEO
            DeviceFilterOption.Alarm -> DeviceFilter.ALARM
        }
