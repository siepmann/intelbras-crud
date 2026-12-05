package org.siepmann.intelbrasdevices.features.form.view

import org.junit.Test
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormField
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormInput
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormUiState
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.components.DeviceKind

class DeviceFormContentTest : SnapshotTest() {
    private fun render(
        name: String,
        ui: DeviceFormUiState = DeviceFormUiState(),
        errors: Map<DeviceFormField, String> = emptyMap(),
        isEditing: Boolean = false,
    ) = snapshot(name, fullScreen = true) {
        DeviceFormContent(
            ui = ui,
            title = if (isEditing) "Editar dispositivo" else "Novo dispositivo",
            isEditing = isEditing,
            errors = errors,
            onInputChange = {},
            onPasswordVisibleChange = {},
            onClose = {},
            onSave = {},
        )
    }

    @Test
    fun withEmptyAlarm_shouldMatchSnapshot() = render("emptyAlarm")

    @Test
    fun withInvalidFields_shouldShowFieldErrors() =
        render(
            "invalidFields",
            errors =
                mapOf(
                    DeviceFormField.Name to "Campo obrigatório",
                    DeviceFormField.MacAddress to
                        "MAC inválido. Use 12 caracteres hexadecimais, como AA:BB:CC:DD:EE:FF",
                    DeviceFormField.Password to "A senha deve ter 4 ou 6 dígitos",
                ),
        )

    @Test
    fun withVideoFilled_shouldShowVideoFields() =
        render(
            "videoFilled",
            DeviceFormUiState(
                input =
                    DeviceFormInput(
                        DeviceKind.Video,
                        "Câmera Garagem",
                        serial = "SN-998",
                        username = "admin",
                        password = "segredo",
                    ),
            ),
        )

    @Test
    fun withPasswordRevealed_shouldShowPasswordText() =
        render(
            "passwordRevealed",
            DeviceFormUiState(
                input = DeviceFormInput(DeviceKind.Alarm, "Central Sala", macAddress = "AA:BB", password = "1234"),
                isPasswordVisible = true,
            ),
        )

    @Test
    fun withDuplicateMac_shouldShowConflictOnMac() =
        render("duplicateMac", errors = mapOf(DeviceFormField.MacAddress to "Já existe uma central com esse MAC"))

    @Test
    fun withEmptyVideo_shouldShowFieldErrors() =
        render(
            "emptyVideoErrors",
            DeviceFormUiState(input = DeviceFormInput(DeviceKind.Video)),
            errors =
                mapOf(
                    DeviceFormField.Name to "Campo obrigatório",
                    DeviceFormField.Serial to "Campo obrigatório",
                    DeviceFormField.Username to "Campo obrigatório",
                    DeviceFormField.Password to "Campo obrigatório",
                ),
        )

    @Test
    fun whenSubmitFails_shouldShowGeneralError() =
        render("submitFailure", DeviceFormUiState(submitError = "Sem conexão com o servidor"))

    @Test
    fun inEditModeWithAlarm_shouldShowPrefilledFieldsWithoutKindPicker() =
        render(
            "editAlarm",
            DeviceFormUiState(
                input =
                    DeviceFormInput(
                        DeviceKind.Alarm,
                        "Central Sala",
                        macAddress = "AA:BB:CC:DD:EE:FF",
                        password = "123456",
                    ),
            ),
            isEditing = true,
        )

    @Test
    fun inEditModeWhenLoadFails_shouldShowError() =
        render("editLoadFailure", DeviceFormUiState(submitError = "Dispositivo não encontrado"), isEditing = true)

    @Test
    fun inEditModeWithVideo_shouldShowPrefilledFieldsWithoutKindPicker() =
        render(
            "editVideo",
            DeviceFormUiState(
                input =
                    DeviceFormInput(
                        DeviceKind.Video,
                        "Câmeras",
                        serial = "ABCDE123456789",
                        username = "Admin",
                        password = "123456",
                    ),
            ),
            isEditing = true,
        )
}
