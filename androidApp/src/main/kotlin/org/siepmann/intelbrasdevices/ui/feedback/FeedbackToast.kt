package org.siepmann.intelbrasdevices.ui.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppFontWeight
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private const val SUCCESS_DURATION_MS = 2_500L
private const val ERROR_DURATION_MS = 4_000L

/** Aviso flutuante no rodapé. */
@Composable
fun FeedbackToast(
    message: FeedbackMessage,
    modifier: Modifier = Modifier,
) {
    Text(
        message.text,
        style = appText(14, AppFontWeight.Semibold).copy(color = Color.White),
        textAlign = TextAlign.Center,
        modifier =
            modifier
                .padding(horizontal = AppSpacing.lg)
                .padding(bottom = AppSpacing.xl)
                .background(
                    if (message.style == FeedbackMessage.Style.Error) AppColor.error else AppColor.surfaceDark,
                    CircleShape,
                ).padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md)
                .semantics(mergeDescendants = true) {},
    )
}

/** Mostra o aviso atual sobre o conteúdo; ele some sozinho depois de alguns segundos. */
@Composable
fun FeedbackHost(
    center: FeedbackCenter,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val message by center.current.collectAsState()
    Box(modifier) {
        content()
        message?.let {
            FeedbackToast(it, Modifier.align(Alignment.BottomCenter))
        }
    }
    message?.let { current ->
        LaunchedEffect(current.id) {
            delay(if (current.style == FeedbackMessage.Style.Error) ERROR_DURATION_MS else SUCCESS_DURATION_MS)
            center.dismiss(current)
        }
    }
}
