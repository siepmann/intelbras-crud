package org.siepmann.intelbrasdevices.features.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.components.ConfirmationDialog
import org.siepmann.intelbrasdevices.ui.components.DeviceActionsSheet
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceListCard
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.components.FilterChips
import org.siepmann.intelbrasdevices.ui.components.SearchBar
import org.siepmann.intelbrasdevices.ui.components.StatusKind
import org.siepmann.intelbrasdevices.ui.components.StatusView
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppFontWeight
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private val SheetCorner = 24.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier,
) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    Box(modifier.fillMaxSize()) {
        DashboardContent(
            state = ui.state,
            totalCount = ui.totalCount,
            syncSummary = ui.syncSummary,
            searchText = ui.searchText,
            onSearchTextChange = viewModel::updateSearchText,
            filter = ui.criteria.filter,
            onFilterChange = viewModel::select,
            onMore = viewModel::showActions,
            onRefresh = { viewModel.refresh() },
            onAdd = viewModel::add,
            isRefreshing = ui.isSyncing,
        )
        ui.actionsTarget?.let { device ->
            ModalBottomSheet(
                onDismissRequest = viewModel::dismissActions,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = AppColor.background,
                shape = RoundedCornerShape(topStart = SheetCorner, topEnd = SheetCorner),
                dragHandle = null,
            ) {
                DeviceActionsSheet(device, onSelect = { viewModel.perform(it) })
            }
        }
        if (ui.deleteTarget != null) {
            ConfirmationDialog(
                title = stringResource(R.string.dashboard_delete_title),
                message = stringResource(R.string.dashboard_delete_message),
                isBusy = ui.isDeleting,
                onConfirm = { viewModel.confirmDelete() },
                onCancel = viewModel::cancelDelete,
            )
        }
    }
}

/** Parte sem estado da tela, usada também nos testes de snapshot. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    state: DashboardState,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    filter: DeviceFilterOption,
    onFilterChange: (DeviceFilterOption) -> Unit,
    onMore: (DeviceRowModel) -> Unit,
    onRefresh: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
    totalCount: Int = 0,
    syncSummary: SyncSummaryModel = SyncSummaryModel.None,
    isRefreshing: Boolean = false,
) {
    val showsControls = state is DashboardState.Content || state == DashboardState.NoResults
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(AppColor.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.lg),
    ) {
        Text(
            stringResource(R.string.dashboard_title),
            style = appText(24, AppFontWeight.Semibold),
            modifier = Modifier.padding(top = AppSpacing.xl).semantics { heading() },
        )
        Text(deviceCount(state, totalCount, syncSummary), style = appText(14))
        if (showsControls) {
            SearchBar(searchText, onSearchTextChange, Modifier.padding(top = AppSpacing.lg).fillMaxWidth())
            FilterChips(filter, onFilterChange, Modifier.padding(top = AppSpacing.md))
        }
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            DashboardBody(state, onMore, onRefresh)
        }
        AddButton(onAdd)
    }
}

@Composable
private fun DashboardBody(
    state: DashboardState,
    onMore: (DeviceRowModel) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        DashboardState.Loading -> StatusView(StatusKind.Loading)
        is DashboardState.Content ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
            ) {
                state.syncError?.let {
                    Text(
                        stringResource(R.string.dashboard_stale_data, it),
                        style = appText(14).copy(color = AppColor.error),
                    )
                }
                DeviceListCard(state.devices, onOpen = {}, onMore = onMore)
            }
        DashboardState.NoResults ->
            StatusView(StatusKind.Empty(stringResource(R.string.dashboard_no_results)))
        DashboardState.Empty ->
            Scrollable { StatusView(StatusKind.Empty(stringResource(R.string.dashboard_empty)), onRetry = onRetry) }
        is DashboardState.Error ->
            Scrollable { StatusView(StatusKind.Error(state.message), onRetry = onRetry) }
    }
}

/** O pull-to-refresh só funciona dentro de uma rolagem, então os estados sem lista também rolam. */
@Composable
private fun Scrollable(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    Row(
        modifier =
            Modifier
                .padding(vertical = AppSpacing.lg)
                .fillMaxWidth()
                .heightIn(min = AppSize.field)
                .clip(CircleShape)
                .background(AppColor.surfaceStrong)
                .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = null, tint = AppColor.textPrimary)
        Text(stringResource(R.string.dashboard_add), style = appText(16))
    }
}

/** Um espaço (e não "") mantém a altura da linha e evita salto no layout. */
@Composable
private fun deviceCount(
    state: DashboardState,
    totalCount: Int,
    summary: SyncSummaryModel,
): String {
    if (state !is DashboardState.Content && state != DashboardState.NoResults) return " "
    val parts =
        listOfNotNull(
            if (totalCount > 0) pluralStringResource(R.plurals.dashboard_devices, totalCount, totalCount) else null,
            if (summary.pending > 0) {
                pluralStringResource(R.plurals.dashboard_pending, summary.pending, summary.pending)
            } else {
                null
            },
            if (summary.failed > 0) {
                pluralStringResource(R.plurals.dashboard_failed, summary.failed, summary.failed)
            } else {
                null
            },
        )
    return if (parts.isEmpty()) " " else parts.joinToString(" · ")
}
