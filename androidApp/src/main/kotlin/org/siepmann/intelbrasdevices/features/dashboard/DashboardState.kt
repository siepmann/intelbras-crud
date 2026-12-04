package org.siepmann.intelbrasdevices.features.dashboard

import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel

sealed interface DashboardState {
    data object Loading : DashboardState

    data class Content(
        val devices: List<DeviceRowModel>,
        val syncError: String?,
    ) : DashboardState

    data object NoResults : DashboardState

    data object Empty : DashboardState

    data class Error(
        val message: String,
    ) : DashboardState
}

/** Busca (já com *debounce*) e filtro que definem o que o banco local devolve. */
data class Criteria(
    val query: String = "",
    val filter: DeviceFilterOption = DeviceFilterOption.All,
) {
    val isActive: Boolean get() = query.isNotEmpty() || filter != DeviceFilterOption.All
}

data class DashboardUiState(
    val searchText: String = "",
    val criteria: Criteria = Criteria(),
    val actionsTarget: DeviceRowModel? = null,
    val deleteTarget: DeviceRowModel? = null,
    val isDeleting: Boolean = false,
    val syncSummary: SyncSummaryModel = SyncSummaryModel.None,
    val totalCount: Int = 0,
    val devices: List<DeviceRowModel>? = null,
    val isSyncing: Boolean = true,
    val syncError: String? = null,
) {
    /** O banco local manda: com dados salvos a lista aparece mesmo se a sincronização falhar. */
    val state: DashboardState
        get() =
            when {
                !devices.isNullOrEmpty() -> DashboardState.Content(devices, syncError)
                devices != null && criteria.isActive -> DashboardState.NoResults
                isSyncing -> DashboardState.Loading
                syncError != null -> DashboardState.Error(syncError)
                devices == null -> DashboardState.Loading
                else -> DashboardState.Empty
            }
}
