package org.siepmann.intelbrasdevices.features.details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailRow
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsModel
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsState
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsViewModel
import org.siepmann.intelbrasdevices.ui.components.DeviceTypeIcon
import org.siepmann.intelbrasdevices.ui.components.StatusKind
import org.siepmann.intelbrasdevices.ui.components.StatusView
import org.siepmann.intelbrasdevices.ui.theme.*

private val NameSpacing = 2.dp

@Composable
fun DeviceDetailsScreen(
    viewModel: DeviceDetailsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DeviceDetailsContent(state, viewModel::back, viewModel::copyValue, modifier)
}

/** Parte sem estado da tela, usada também nos testes de snapshot. */
@Composable
fun DeviceDetailsContent(
    state: DeviceDetailsState,
    onBack: () -> Unit,
    onCopy: (DeviceDetailRow) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(AppColor.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.lg),
    ) {
        Header(onBack)
        when (state) {
            DeviceDetailsState.Loading -> StatusView(StatusKind.Loading)
            DeviceDetailsState.NotFound ->
                StatusView(StatusKind.Empty(stringResource(R.string.common_not_found)))

            is DeviceDetailsState.Content ->
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(vertical = AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
                ) {
                    Summary(state.model)
                    Rows(state.model.rows, onCopy)
                }
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Row(
        modifier = Modifier.padding(top = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(AppSize.minTouchTarget).clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.common_back),
                tint = AppColor.textPrimary,
            )
        }
        Text(
            stringResource(R.string.details_title),
            style = appText(20, AppFontWeight.Semibold),
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun Summary(model: DeviceDetailsModel) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DeviceTypeIcon(model.kind)
            Column(verticalArrangement = Arrangement.spacedBy(NameSpacing)) {
                Text(model.name, style = appText(18, AppFontWeight.Semibold))
                Text(stringResource(R.string.details_active), style = appText(14))
            }
        }
    }
}

@Composable
private fun Rows(
    rows: List<DeviceDetailRow>,
    onCopy: (DeviceDetailRow) -> Unit,
) {
    AppCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = AppSize.icon),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(row.label, style = appText(16), modifier = Modifier.weight(1f))
                    Text(row.value, style = appText(16))
                    if (row.isCopyable) {
                        Icon(
                            painterResource(R.drawable.ic_copy),
                            contentDescription = stringResource(R.string.details_copy, row.label),
                            tint = AppColor.textPrimary,
                            modifier = Modifier.size(AppSize.icon).clickable(role = Role.Button) { onCopy(row) },
                        )
                    }
                }
            }
        }
    }
}
