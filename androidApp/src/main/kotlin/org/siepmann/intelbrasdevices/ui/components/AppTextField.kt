package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppRadius
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private val FieldMinHeight = 56.dp
private val FloatingOffset = (-8).dp
private val RestingOffset = 17.dp
private const val FLOATING_SIZE = 12
private const val RESTING_SIZE = 16

/**
 * Campo de formulário com o título como rótulo flutuante (dentro do campo vazio e sobre a borda quando
 * preenchido/focado), mensagem de erro e, opcionalmente, botão de mostrar/ocultar o texto.
 */
@Composable
fun AppTextField(
    title: String,
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    isSecure: Boolean = false,
    isRevealed: Boolean = true,
    onRevealChange: (Boolean) -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
) {
    var isFocused by remember { mutableStateOf(false) }
    val isFloating = isFocused || text.isNotEmpty()
    val shape = RoundedCornerShape(AppRadius.card)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        Box {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = FieldMinHeight)
                        .background(AppColor.background, shape)
                        .border(AppSize.border, if (error == null) AppColor.borderField else AppColor.error, shape)
                        .padding(start = AppSpacing.lg, end = if (isSecure) AppSpacing.xs else AppSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier.weight(1f).onFocusChanged { isFocused = it.isFocused },
                    singleLine = true,
                    textStyle = appText(RESTING_SIZE),
                    cursorBrush = SolidColor(AppColor.primary),
                    visualTransformation =
                        if (isSecure && !isRevealed) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions =
                        KeyboardOptions(
                            capitalization = capitalization,
                            autoCorrectEnabled = false,
                            keyboardType = keyboardType,
                        ),
                )
                if (isSecure) {
                    RevealButton(isRevealed) { onRevealChange(!isRevealed) }
                }
            }
            FloatingLabel(title, isFloating, error != null)
        }
        if (error != null) {
            Text(error, style = appText(FLOATING_SIZE).copy(color = AppColor.error))
        }
    }
}

@Composable
private fun RevealButton(
    isRevealed: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.size(AppSize.minTouchTarget).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(if (isRevealed) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
            contentDescription =
                stringResource(
                    if (isRevealed) R.string.form_hide_password else R.string.form_show_password,
                ),
            tint = AppColor.textSecondary,
        )
    }
}

@Composable
private fun FloatingLabel(
    title: String,
    isFloating: Boolean,
    hasError: Boolean,
) {
    Text(
        title,
        style =
            appText(if (isFloating) FLOATING_SIZE else RESTING_SIZE)
                .copy(color = if (hasError) AppColor.error else AppColor.textSecondary),
        modifier =
            Modifier
                .padding(start = if (isFloating) AppSpacing.md else AppSpacing.lg)
                .offset(y = if (isFloating) FloatingOffset else RestingOffset)
                .then(if (isFloating) Modifier.background(AppColor.background) else Modifier)
                .padding(horizontal = if (isFloating) AppSpacing.xs else 0.dp),
    )
}
