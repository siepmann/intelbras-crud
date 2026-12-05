package org.siepmann.intelbrasdevices.features.dashboard.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.SyncSummaryModel
import org.siepmann.intelbrasdevices.models.Device
import org.siepmann.intelbrasdevices.models.DeviceDraft
import org.siepmann.intelbrasdevices.models.DeviceFilter
import org.siepmann.intelbrasdevices.models.DeviceType
import org.siepmann.intelbrasdevices.models.SyncState
import org.siepmann.intelbrasdevices.repository.DeviceRepository
import org.siepmann.intelbrasdevices.repository.OfflineSync
import org.siepmann.intelbrasdevices.repository.SyncReport
import org.siepmann.intelbrasdevices.repository.SyncSummary
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.components.DeviceSyncState

class SharedDeviceListingTest {
    private val repository = RepositoryFake()
    private val sync = SyncFake()
    private val sut = SharedDeviceListing(repository, sync)

    @Test
    fun observeDevices_shouldMapDevicesAndFormatMac() =
        runBlocking {
            repository.devices =
                listOf(
                    Device.Alarm("1", "Central", isFavorite = true, macAddress = "AABBCCDDEEFF", password = "1234"),
                    Device.Video(
                        "2",
                        "Câmera",
                        serial = "SN-1",
                        username = "admin",
                        password = "x",
                        syncState = SyncState.FAILED,
                    ),
                )

            val rows = sut.observeDevices("sala", DeviceFilterOption.Video).first()

            assertEquals(
                listOf(
                    DeviceRowModel("1", "Central", "AA:BB:CC:DD:EE:FF", DeviceKind.Alarm, isFavorite = true),
                    DeviceRowModel("2", "Câmera", "SN-1", DeviceKind.Video, false, DeviceSyncState.Failed),
                ),
                rows,
            )
            assertEquals("sala" to DeviceFilter.VIDEO, repository.lastQuery)
        }

    @Test
    fun observeTotalCount_shouldIgnoreSearchAndFilter() =
        runBlocking {
            repository.devices = listOf(Device.Alarm("1", "Central", macAddress = "AABBCCDDEEFF", password = "1234"))

            assertEquals(1, sut.observeTotalCount().first())
            assertEquals("" to DeviceFilter.ALL, repository.lastQuery)
        }

    @Test
    fun delete_shouldMapKindToDeviceType() =
        runBlocking {
            sut.delete("1", DeviceKind.Alarm)
            sut.delete("2", DeviceKind.Video)

            assertEquals(listOf("1" to DeviceType.ALARM, "2" to DeviceType.VIDEO), repository.deleted)
        }

    @Test
    fun observeSyncSummary_shouldMapCounters() =
        runBlocking {
            assertEquals(SyncSummaryModel(pending = 2, failed = 1), sut.observeSyncSummary().first())
        }

    @Test
    fun retryAndDiscard_shouldForwardToOfflineSync() =
        runBlocking {
            sut.retrySync("1")
            sut.discardChanges("2")

            assertEquals(listOf("1"), sync.retried)
            assertEquals(listOf("2"), sync.discarded)
        }

    private class RepositoryFake : DeviceRepository {
        var devices: List<Device> = emptyList()
        var lastQuery: Pair<String, DeviceFilter>? = null
        val deleted = mutableListOf<Pair<String, DeviceType>>()

        override fun observeDevices(
            query: String,
            filter: DeviceFilter,
        ): Flow<List<Device>> {
            lastQuery = query to filter
            return flowOf(devices)
        }

        override fun observeDevice(id: String): Flow<Device?> = MutableStateFlow(null)

        override suspend fun refresh() = Unit

        override suspend fun create(draft: DeviceDraft) = WriteOutcome.SYNCED

        override suspend fun update(
            id: String,
            draft: DeviceDraft,
        ) = WriteOutcome.SYNCED

        override suspend fun delete(
            id: String,
            type: DeviceType,
        ): WriteOutcome {
            deleted += id to type
            return WriteOutcome.SYNCED
        }

        override suspend fun setFavorite(
            id: String,
            favorite: Boolean,
        ) = Unit
    }

    private class SyncFake : OfflineSync {
        val retried = mutableListOf<String>()
        val discarded = mutableListOf<String>()

        override fun start() = Unit

        override fun observeSummary(): Flow<SyncSummary> = flowOf(SyncSummary(pending = 2, failed = 1))

        override fun observeReconnections(): Flow<Unit> = flowOf(Unit)

        override suspend fun syncNow(): SyncReport = error("não usado")

        override suspend fun retry(deviceId: String) {
            retried += deviceId
        }

        override suspend fun discard(deviceId: String) {
            discarded += deviceId
        }
    }
}
