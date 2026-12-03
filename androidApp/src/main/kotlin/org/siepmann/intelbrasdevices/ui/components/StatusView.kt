package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.theme.*

private val StatusPadding = 32.dp

@Composable
fun StatusView(
    kind: StatusKind,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(StatusPadding),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (kind) {
            StatusKind.Loading -> CircularProgressIndicator(color = AppColor.primary)
            is StatusKind.Empty -> Message(kind.message, onRetry)
            is StatusKind.Error -> Message(kind.message, onRetry)
        }
    }
}

@Composable
private fun Message(
    message: String,
    onRetry: (() -> Unit)?,
) {
    Text(message, style = appText(16), textAlign = TextAlign.Center)
    if (onRetry != null) {
        Box(
            modifier = Modifier.heightIn(min = AppSize.minTouchTarget).clickable(onClick = onRetry),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(R.string.common_retry),
                style = appText(14, AppFontWeight.Semibold).copy(color = AppColor.primary),
            )
        }
    }
}
