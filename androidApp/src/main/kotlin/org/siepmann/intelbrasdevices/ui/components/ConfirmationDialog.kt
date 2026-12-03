package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppFontWeight
import org.siepmann.intelbrasdevices.ui.theme.AppRadius
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private const val SCRIM_ALPHA = 0.4f
private val SpinnerSize = 20.dp
private val SpinnerStroke = 2.dp

/** Diálogo de confirmação sobre fundo escurecido, com ação destrutiva e cancelar. */
@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    confirmTitle: String = stringResource(R.string.common_confirm),
    cancelTitle: String = stringResource(R.string.common_cancel),
    isBusy: Boolean = false,
) {
    val noIndication = remember { MutableInteractionSource() }
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = SCRIM_ALPHA))
                .clickable(interactionSource = noIndication, indication = null, enabled = !isBusy, onClick = onCancel),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier =
                Modifier
                    .padding(horizontal = AppSpacing.xl)
                    .background(AppColor.surface, RoundedCornerShape(AppRadius.dialog))
                    .clickable(interactionSource = noIndication, indication = null) {}
                    .padding(AppSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
        ) {
            Text(title, style = appText(20, AppFontWeight.Semibold), modifier = Modifier.semantics { heading() })
            Text(message, style = appText(16))
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = AppSize.field)
                            .background(AppColor.error, CircleShape)
                            .clickable(enabled = !isBusy, onClick = onConfirm),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(SpinnerSize),
                            color = Color.White,
                            strokeWidth = SpinnerStroke,
                        )
                    } else {
                        Text(confirmTitle, style = appText(16, AppFontWeight.Semibold).copy(color = Color.White))
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = AppSize.field)
                            .border(BorderStroke(AppSize.border, AppColor.borderButton), CircleShape)
                            .clickable(enabled = !isBusy, onClick = onCancel),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(cancelTitle, style = appText(16, AppFontWeight.Semibold))
                }
            }
        }
    }
}
