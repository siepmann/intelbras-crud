package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.theme.AppCard
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppFontWeight
import org.siepmann.intelbrasdevices.ui.theme.AppRadius
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

data class DeviceRowModel(
    val id: String,
    val name: String,
    val subtitle: String,
    val kind: DeviceKind,
    val isFavorite: Boolean,
    val syncState: DeviceSyncState = DeviceSyncState.Synced,
)

/** Situação do dispositivo em relação ao servidor; só `Pending` e `Failed` mostram selo. */
enum class DeviceSyncState { Synced, Pending, Failed }

private const val FAILED_BADGE_ALPHA = 0.1f
private val BadgeVerticalPadding = 2.dp
private val RowVerticalPadding = 10.dp
private val TextSpacing = 2.dp

/** Selo "Pendente" (aguardando conexão) ou "Falhou" (o servidor recusou o envio). */
@Composable
fun SyncBadge(
    state: DeviceSyncState,
    modifier: Modifier = Modifier,
) {
    if (state == DeviceSyncState.Synced) return
    val isFailed = state == DeviceSyncState.Failed
    Text(
        stringResource(if (isFailed) R.string.sync_failed else R.string.sync_pending),
        style =
            appText(12, AppFontWeight.Semibold)
                .copy(color = if (isFailed) AppColor.error else AppColor.textPrimary),
        maxLines = 1,
        softWrap = false,
        modifier =
            modifier
                .background(
                    if (isFailed) AppColor.error.copy(alpha = FAILED_BADGE_ALPHA) else AppColor.surfaceStrong,
                    CircleShape,
                ).padding(horizontal = AppSpacing.sm, vertical = BadgeVerticalPadding),
    )
}

/** Quadrado com borda que abre a linha, com o ícone do tipo do dispositivo. */
@Composable
fun DeviceTypeIcon(
    kind: DeviceKind,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(AppRadius.card)
    val description = stringResource(kind.titleRes)
    Box(
        modifier =
            modifier
                .size(AppSize.deviceIcon)
                .background(AppColor.background, shape)
                .border(AppSize.border, AppColor.surfaceStrong, shape)
                .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(kind.iconRes),
            contentDescription = null,
            tint = AppColor.textPrimary,
            modifier = Modifier.size(AppSize.icon),
        )
    }
}

@Composable
fun DeviceRow(
    model: DeviceRowModel,
    onOpen: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(
                    start = AppSpacing.lg,
                    end = AppSpacing.xs,
                    top = RowVerticalPadding,
                    bottom = RowVerticalPadding,
                ),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DeviceTypeIcon(model.kind)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TextSpacing)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    model.name,
                    style = appText(16, AppFontWeight.Semibold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                SyncBadge(model.syncState)
            }
            Text(model.subtitle, style = appText(14), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val moreDescription = stringResource(R.string.dashboard_more_actions, model.name)
        Box(
            modifier = Modifier.size(AppSize.minTouchTarget).clickable(onClick = onMore),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_more_vertical),
                contentDescription = moreDescription,
                tint = AppColor.textPrimary,
            )
        }
    }
}

/** Todos os dispositivos dentro de um único cartão, separados por divisores. */
@Composable
fun DeviceListCard(
    devices: List<DeviceRowModel>,
    onOpen: (DeviceRowModel) -> Unit,
    onMore: (DeviceRowModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier) {
        devices.forEachIndexed { index, device ->
            if (index > 0) {
                Box(
                    Modifier
                        .padding(horizontal = AppSpacing.lg)
                        .fillMaxWidth()
                        .height(AppSize.border)
                        .background(AppColor.surfaceStrong),
                )
            }
            DeviceRow(device, onOpen = { onOpen(device) }, onMore = { onMore(device) })
        }
    }
}
