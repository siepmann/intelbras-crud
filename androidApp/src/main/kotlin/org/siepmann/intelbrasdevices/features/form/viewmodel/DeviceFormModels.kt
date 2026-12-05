package org.siepmann.intelbrasdevices.features.form.viewmodel

import androidx.annotation.StringRes
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.ui.components.DeviceKind

enum class DeviceFormField { Name, MacAddress, Serial, Username, Password }

enum class DeviceFormIssue {
    Required,
    InvalidMac,
    InvalidPassword,
    InvalidSerial,
    Duplicate,
    ;

    @StringRes
    fun messageRes(field: DeviceFormField): Int =
        when (this) {
            Required -> R.string.form_required
            InvalidMac -> R.string.form_invalid_mac
            InvalidPassword -> R.string.form_invalid_password
            InvalidSerial -> R.string.form_invalid_serial
            Duplicate ->
                if (field == DeviceFormField.MacAddress) R.string.form_duplicate_mac else R.string.form_duplicate_serial
        }
}

/** Texto digitado no formulário; a normalização e a validação ficam no módulo compartilhado. */
data class DeviceFormInput(
    val kind: DeviceKind = DeviceKind.Alarm,
    val name: String = "",
    val macAddress: String = "",
    val serial: String = "",
    val username: String = "",
    val password: String = "",
)

sealed interface DeviceFormMode {
    data object Create : DeviceFormMode

    data class Edit(
        val id: String,
    ) : DeviceFormMode
}

sealed class DeviceFormError(
    message: String?,
) : Exception(message) {
    class Conflict(
        val field: DeviceFormField,
    ) : DeviceFormError(null)

    class Failure(
        message: String,
    ) : DeviceFormError(message)
}
