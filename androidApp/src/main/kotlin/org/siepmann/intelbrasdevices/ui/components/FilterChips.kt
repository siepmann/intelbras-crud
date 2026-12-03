package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private val ChipPadding = 14.dp

@Composable
fun FilterChips(
    selection: DeviceFilterOption,
    onSelect: (DeviceFilterOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        DeviceFilterOption.entries.forEach { option ->
            val isSelected = option == selection
            Box(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) AppColor.primarySoft else AppColor.surfaceStrong)
                        .clickable { onSelect(option) }
                        .semantics { selected = isSelected }
                        .padding(horizontal = ChipPadding)
                        .heightIn(min = AppSize.chip),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(option.titleRes),
                    style = appText(14).copy(color = if (isSelected) AppColor.primary else AppColor.textPrimary),
                )
            }
        }
    }
}
