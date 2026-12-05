package org.siepmann.intelbrasdevices.features.dashboard.view

import org.junit.Test
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.DashboardState
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.SyncSummaryModel
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.components.DeviceSyncState

class DashboardContentTest : SnapshotTest() {
    private val alarm = DeviceRowModel("1", "Central Sala", "AABBCCDDEEFF", DeviceKind.Alarm, isFavorite = true)
    private val video = DeviceRowModel("2", "Câmera Garagem", "SN-998", DeviceKind.Video, isFavorite = false)

    private fun render(
        name: String,
        state: DashboardState,
        totalCount: Int = 0,
        syncSummary: SyncSummaryModel = SyncSummaryModel.None,
        searchText: String = "",
        filter: DeviceFilterOption = DeviceFilterOption.All,
    ) = snapshot(name, fullScreen = true) {
        DashboardContent(
            state = state,
            searchText = searchText,
            onSearchTextChange = {},
            filter = filter,
            onFilterChange = {},
            onMore = {},
            onRefresh = {},
            onAdd = {},
            totalCount = totalCount,
            syncSummary = syncSummary,
        )
    }

    @Test
    fun withLoading_shouldMatchSnapshot() = render("loading", DashboardState.Loading)

    @Test
    fun withDevices_shouldMatchSnapshot() =
        render("devices", DashboardState.Content(listOf(alarm, video), syncError = null), totalCount = 2)

    @Test
    fun withPendingAndFailedDevices_shouldShowBadgesAndCounters() =
        render(
            "pendingAndFailed",
            DashboardState.Content(
                listOf(
                    alarm.copy(syncState = DeviceSyncState.Pending),
                    video.copy(syncState = DeviceSyncState.Failed),
                    DeviceRowModel("3", "Câmera Quintal", "SN-777", DeviceKind.Video, isFavorite = false),
                ),
                syncError = null,
            ),
            totalCount = 3,
            syncSummary = SyncSummaryModel(pending = 1, failed = 1),
        )

    @Test
    fun withDevicesAndSyncError_shouldShowNotice() =
        render("syncError", DashboardState.Content(listOf(alarm), syncError = "Sem conexão."), totalCount = 1)

    @Test
    fun withSearchAndFilter_shouldShowFilledSearchAndSelectedChip() =
        render(
            "searchAndFilter",
            DashboardState.Content(listOf(alarm), syncError = null),
            totalCount = 3,
            searchText = "sala",
            filter = DeviceFilterOption.Alarm,
        )

    @Test
    fun withNoResults_shouldKeepSearchAndShowMessage() =
        render(
            "noResults",
            DashboardState.NoResults,
            totalCount = 3,
            searchText = "xyz",
            filter = DeviceFilterOption.Favorites,
        )

    @Test
    fun withEmpty_shouldMatchSnapshot() = render("empty", DashboardState.Empty)

    @Test
    fun withError_shouldMatchSnapshot() = render("error", DashboardState.Error("Sem conexão com o servidor"))
}
