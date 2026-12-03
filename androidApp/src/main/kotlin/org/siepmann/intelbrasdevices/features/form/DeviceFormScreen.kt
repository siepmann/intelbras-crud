package org.siepmann.intelbrasdevices.features.form

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.components.AppTextField
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.theme.AppColor
import org.siepmann.intelbrasdevices.ui.theme.AppFontWeight
import org.siepmann.intelbrasdevices.ui.theme.AppRadius
import org.siepmann.intelbrasdevices.ui.theme.AppSize
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing
import org.siepmann.intelbrasdevices.ui.theme.appText

private val SegmentPadding = 4.dp
private val SegmentHeight = 40.dp
private val SpinnerSize = 20.dp
private val SpinnerStroke = 2.dp

@Composable
fun DeviceFormScreen(
    viewModel: DeviceFormViewModel,
    modifier: Modifier = Modifier,
) {
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val errors =
        DeviceFormField.entries
            .mapNotNull { field ->
                viewModel.errorMessage(field)?.let { field to it }
            }.toMap()
    DeviceFormContent(
        ui = ui,
        title = viewModel.title,
        isEditing = viewModel.isEditing,
        errors = errors,
        onInputChange = viewModel::updateInput,
        onPasswordVisibleChange = viewModel::setPasswordVisible,
        onClose = viewModel::cancel,
        onSave = { viewModel.submit() },
        modifier = modifier,
    )
}

/** Parte sem estado da tela, usada também nos testes de snapshot. */
@Composable
fun DeviceFormContent(
    ui: DeviceFormUiState,
    title: String,
    isEditing: Boolean,
    errors: Map<DeviceFormField, String>,
    onInputChange: ((DeviceFormInput) -> DeviceFormInput) -> Unit,
    onPasswordVisibleChange: (Boolean) -> Unit,
    onClose: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(AppColor.background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = AppSpacing.lg),
    ) {
        Header(title, ui.isSaving, onClose, onSave)
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(vertical = AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.lg),
        ) {
            if (!isEditing) {
                KindPicker(ui.input.kind) { kind -> onInputChange { it.copy(kind = kind) } }
            }
            Fields(ui, errors, onInputChange, onPasswordVisibleChange)
            ui.submitError?.let { Text(it, style = appText(14).copy(color = AppColor.error)) }
        }
    }
}

@Composable
private fun Header(
    title: String,
    isSaving: Boolean,
    onClose: () -> Unit,
    onSave: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(top = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(AppSize.minTouchTarget).clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.common_close),
                tint = AppColor.textPrimary,
            )
        }
        Text(title, style = appText(20, AppFontWeight.Semibold), modifier = Modifier.semantics { heading() })
        Box(Modifier.weight(1f))
        Box(
            Modifier
                .defaultMinSize(AppSize.minTouchTarget, AppSize.minTouchTarget)
                .clickable(enabled = !isSaving, role = Role.Button, onClick = onSave),
            contentAlignment = Alignment.Center,
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(SpinnerSize),
                    color = AppColor.primary,
                    strokeWidth = SpinnerStroke,
                )
            } else {
                Text(
                    stringResource(R.string.common_save),
                    style = appText(16, AppFontWeight.Semibold).copy(color = AppColor.primary),
                )
            }
        }
    }
}

@Composable
private fun KindPicker(
    selected: DeviceKind,
    onSelect: (DeviceKind) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Text(stringResource(R.string.form_device_type), style = appText(14, AppFontWeight.Semibold))
        Row(
            Modifier
                .fillMaxWidth()
                .background(AppColor.surfaceStrong, RoundedCornerShape(AppRadius.card))
                .padding(SegmentPadding),
        ) {
            Segment(R.string.kind_alarm, selected == DeviceKind.Alarm, Modifier.weight(1f)) {
                onSelect(DeviceKind.Alarm)
            }
            Segment(R.string.kind_video_type, selected == DeviceKind.Video, Modifier.weight(1f)) {
                onSelect(DeviceKind.Video)
            }
        }
    }
}

@Composable
private fun Segment(
    titleRes: Int,
    isSelected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(AppRadius.card)
    Box(
        modifier
            .heightIn(min = SegmentHeight)
            .background(if (isSelected) AppColor.background else AppColor.surfaceStrong, shape)
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(titleRes),
            style =
                appText(14, AppFontWeight.Semibold)
                    .copy(color = if (isSelected) AppColor.primary else AppColor.textPrimary),
        )
    }
}

@Composable
private fun Fields(
    ui: DeviceFormUiState,
    errors: Map<DeviceFormField, String>,
    onInputChange: ((DeviceFormInput) -> DeviceFormInput) -> Unit,
    onPasswordVisibleChange: (Boolean) -> Unit,
) {
    val input = ui.input
    val field = Modifier.fillMaxWidth()
    AppTextField(
        title = stringResource(R.string.form_name),
        text = input.name,
        onTextChange = { value -> onInputChange { it.copy(name = value) } },
        modifier = field,
        error = errors[DeviceFormField.Name],
    )
    when (input.kind) {
        DeviceKind.Alarm -> {
            AppTextField(
                title = stringResource(R.string.form_mac_address),
                text = input.macAddress,
                onTextChange = { value -> onInputChange { it.copy(macAddress = value) } },
                modifier = field,
                error = errors[DeviceFormField.MacAddress],
                keyboardType = KeyboardType.Ascii,
                capitalization = KeyboardCapitalization.Characters,
            )
            PasswordField(ui, errors, onInputChange, onPasswordVisibleChange, KeyboardType.Number)
        }
        DeviceKind.Video -> {
            AppTextField(
                title = stringResource(R.string.form_serial),
                text = input.serial,
                onTextChange = { value -> onInputChange { it.copy(serial = value) } },
                modifier = field,
                error = errors[DeviceFormField.Serial],
                capitalization = KeyboardCapitalization.Characters,
            )
            AppTextField(
                title = stringResource(R.string.form_username),
                text = input.username,
                onTextChange = { value -> onInputChange { it.copy(username = value) } },
                modifier = field,
                error = errors[DeviceFormField.Username],
                capitalization = KeyboardCapitalization.None,
            )
            PasswordField(ui, errors, onInputChange, onPasswordVisibleChange, KeyboardType.Text)
        }
    }
}

@Composable
private fun PasswordField(
    ui: DeviceFormUiState,
    errors: Map<DeviceFormField, String>,
    onInputChange: ((DeviceFormInput) -> DeviceFormInput) -> Unit,
    onPasswordVisibleChange: (Boolean) -> Unit,
    keyboardType: KeyboardType,
) {
    AppTextField(
        title = stringResource(R.string.form_password),
        text = ui.input.password,
        onTextChange = { value -> onInputChange { it.copy(password = value) } },
        modifier = Modifier.fillMaxWidth(),
        error = errors[DeviceFormField.Password],
        isSecure = true,
        isRevealed = ui.isPasswordVisible,
        onRevealChange = onPasswordVisibleChange,
        keyboardType = keyboardType,
    )
}
