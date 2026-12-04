package org.siepmann.intelbrasdevices.features.dashboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption

class DashboardViewModelTest : DashboardViewModelTestBase() {
    @Test
    fun initialState_shouldBeLoading() {
        assertEquals(DashboardState.Loading, makeSut().state)
    }

    @Test
    fun start_withStoredDevices_shouldShowContent() {
        listing.emissions = listOf(listOf(device))
        val sut = makeSut()

        idle()

        assertEquals(DashboardState.Content(listOf(device), syncError = null), sut.state)
        assertEquals(1, listing.refreshCallCount)
    }

    @Test
    fun start_withNoDevices_shouldShowEmpty() {
        listing.emissions = listOf(emptyList())
        val sut = makeSut()

        idle()

        assertEquals(DashboardState.Empty, sut.state)
    }

    @Test
    fun start_whenRefreshFailsWithoutDevices_shouldShowError() {
        listing.emissions = listOf(emptyList())
        listing.refreshError = networkError
        val sut = makeSut()

        idle()

        assertEquals(DashboardState.Error("Sem conexão com a internet."), sut.state)
    }

    @Test
    fun start_whenRefreshFailsWithStoredDevices_shouldKeepContent() {
        listing.emissions = listOf(listOf(device))
        listing.refreshError = networkError
        val sut = makeSut()

        idle()

        assertEquals(DashboardState.Content(listOf(device), "Sem conexão com a internet."), sut.state)
    }

    @Test
    fun refresh_afterError_shouldRecover() {
        listing.emissions = listOf(emptyList())
        listing.refreshError = networkError
        val sut = makeSut()
        idle()

        listing.refreshError = null
        sut.refresh()
        idle()

        assertEquals(DashboardState.Empty, sut.state)
        assertEquals(2, listing.refreshCallCount)
    }

    @Test
    fun refresh_whileSyncing_shouldIgnoreRepeatedCalls() {
        val sut = makeSut()

        val repeated = sut.refresh()
        idle()

        assertNull(repeated)
        assertEquals(1, listing.refreshCallCount)
    }

    @Test
    fun updateSearchText_shouldShowTextImmediatelyAndWaitForDebounce() {
        val sut = makeSut()
        idle()

        sut.updateSearchText("sal")

        assertEquals("sal", sut.uiState.value.searchText)
        assertEquals("", sut.uiState.value.criteria.query)
        idle()
        assertEquals("sal", sut.uiState.value.criteria.query)
    }

    @Test
    fun updateSearchText_whenTypingFast_shouldApplyOnlyTheLastText() {
        val sut = makeSut()
        idle()

        sut.updateSearchText("s")
        sut.updateSearchText("sa")
        sut.updateSearchText("sala")
        idle()

        assertEquals("sala", sut.uiState.value.criteria.query)
        assertEquals(listOf(Criteria(), Criteria("sala")), listing.observedCriteria)
    }

    @Test
    fun updateSearchText_shouldTrimWhitespace() {
        val sut = makeSut()

        sut.updateSearchText("  sala ")
        idle()

        assertEquals("sala", sut.uiState.value.criteria.query)
    }

    @Test
    fun select_shouldChangeFilterWithoutDebounce() {
        val sut = makeSut()

        sut.select(DeviceFilterOption.Favorites)

        assertEquals(DeviceFilterOption.Favorites, sut.uiState.value.criteria.filter)
    }

    @Test
    fun observe_afterSearchAndFilter_shouldQueryWithBothCriteria() {
        val sut = makeSut()
        sut.updateSearchText("sala")
        idle()
        sut.select(DeviceFilterOption.Alarm)
        idle()

        assertEquals(Criteria("sala", DeviceFilterOption.Alarm), listing.observedCriteria.last())
    }

    @Test
    fun observe_whenSearchMatchesNothing_shouldShowNoResults() {
        listing.emissionsForCriteria =
            { query, _ -> if (query.isEmpty()) listOf(listOf(device)) else listOf(emptyList()) }
        val sut = makeSut()
        idle()

        sut.updateSearchText("xyz")
        idle()

        assertEquals(DashboardState.NoResults, sut.state)
    }

    @Test
    fun observe_whenFilterMatchesNothing_shouldShowNoResultsInsteadOfEmpty() {
        listing.emissionsForCriteria = { _, filter ->
            if (filter == DeviceFilterOption.All) listOf(listOf(device)) else listOf(emptyList())
        }
        val sut = makeSut()
        idle()

        sut.select(DeviceFilterOption.Favorites)
        idle()

        assertEquals(DashboardState.NoResults, sut.state)
    }

    @Test
    fun observeTotalCount_shouldExposeLatestTotalRegardlessOfFilter() {
        listing.totals = listOf(3, 4)
        listing.emissions = listOf(listOf(device))
        val sut = makeSut()
        sut.select(DeviceFilterOption.Favorites)

        idle()

        assertEquals(4, sut.uiState.value.totalCount)
    }

    @Test
    fun observeSyncSummary_shouldExposeLatestSummary() {
        listing.summaries = listOf(SyncSummaryModel(1, 0), SyncSummaryModel(2, 1))
        val sut = makeSut()

        idle()

        assertEquals(SyncSummaryModel(2, 1), sut.uiState.value.syncSummary)
    }
}
