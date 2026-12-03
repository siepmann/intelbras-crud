package org.siepmann.intelbrasdevices.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppFontWeight
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private val RowMinHeight = 56.dp

/** Conteúdo do bottom sheet com as ações de um dispositivo; o título é o tipo (Alarme ou Câmera). */
@Composable
fun DeviceActionsSheet(
    device: DeviceRowModel,
    onSelect: (DeviceAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().background(AppColor.background).padding(bottom = AppSpacing.xl),
    ) {
        Text(
            stringResource(device.kind.titleRes),
            style = appText(16, AppFontWeight.Semibold),
            textAlign = TextAlign.Center,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppSpacing.xl)
                    .semantics { heading() },
        )
        DeviceAction.availableFor(device).forEach { action ->
            if (action == DeviceAction.Delete) {
                Box(
                    Modifier
                        .padding(horizontal = AppSpacing.lg)
                        .fillMaxWidth()
                        .height(AppSize.border)
                        .background(AppColor.surfaceStrong),
                )
            }
            ActionRow(action, device, onSelect)
        }
    }
}

@Composable
private fun ActionRow(
    action: DeviceAction,
    device: DeviceRowModel,
    onSelect: (DeviceAction) -> Unit,
) {
    val color = if (action == DeviceAction.Delete) AppColor.error else AppColor.textPrimary
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = RowMinHeight)
                .clickable { onSelect(action) }
                .padding(horizontal = AppSpacing.xl),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(iconFor(action, device.isFavorite)),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(AppSize.icon),
        )
        Text(stringResource(titleFor(action, device.isFavorite)), style = appText(16).copy(color = color))
    }
}

@StringRes
private fun titleFor(
    action: DeviceAction,
    isFavorite: Boolean,
): Int =
    when (action) {
        DeviceAction.Info -> R.string.action_info
        DeviceAction.Edit -> R.string.action_edit
        DeviceAction.RetrySync -> R.string.action_retry_sync
        DeviceAction.DiscardChanges -> R.string.action_discard_changes
        DeviceAction.ToggleFavorite -> if (isFavorite) R.string.action_unfavorite else R.string.action_favorite
        DeviceAction.Delete -> R.string.action_delete
    }

@DrawableRes
private fun iconFor(
    action: DeviceAction,
    isFavorite: Boolean,
): Int =
    when (action) {
        DeviceAction.Info -> R.drawable.ic_info
        DeviceAction.Edit -> R.drawable.ic_edit
        DeviceAction.RetrySync -> R.drawable.ic_refresh
        DeviceAction.DiscardChanges -> R.drawable.ic_undo
        DeviceAction.ToggleFavorite -> if (isFavorite) R.drawable.ic_unbookmark else R.drawable.ic_bookmark
        DeviceAction.Delete -> R.drawable.ic_delete
    }
