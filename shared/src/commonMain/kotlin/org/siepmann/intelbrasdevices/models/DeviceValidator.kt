package org.siepmann.intelbrasdevices.models

object DeviceValidator {
    private const val MAC_LENGTH = 12
    const val SERIAL_LENGTH = 13
    private val macSeparators = Regex("[:\\-]")
    private val macPattern = Regex("^[0-9A-F]{$MAC_LENGTH}$")
    private val alarmPasswordPattern = Regex("^(\\d{4}|\\d{6})$")

    fun validate(draft: DeviceDraft): ValidationResult {
        val errors = mutableListOf<FieldError>()
        if (draft.name.isBlank()) errors += FieldError(DeviceField.NAME, FieldIssue.REQUIRED)

        val normalized =
            when (draft) {
                is DeviceDraft.Alarm -> validateAlarm(draft, errors)
                is DeviceDraft.Video -> validateVideo(draft, errors)
            }
        return if (errors.isEmpty()) ValidationResult.Valid(normalized) else ValidationResult.Invalid(errors)
    }

    /** Remove `:` e `-` e deixa em maiúsculas (formato esperado pela API). */
    fun normalizeMac(raw: String): String = raw.trim().replace(macSeparators, "").uppercase()

    /** `AABBCCDDEEFF` → `AA:BB:CC:DD:EE:FF`; valores fora do padrão são devolvidos como estão. */
    fun formatMac(mac: String): String {
        val normalized = normalizeMac(mac)
        return if (macPattern.matches(normalized)) normalized.chunked(2).joinToString(":") else mac
    }

    private fun validateAlarm(
        draft: DeviceDraft.Alarm,
        errors: MutableList<FieldError>,
    ): DeviceDraft {
        val mac = normalizeMac(draft.macAddress)
        when {
            mac.isEmpty() -> errors += FieldError(DeviceField.MAC_ADDRESS, FieldIssue.REQUIRED)
            !macPattern.matches(mac) -> errors += FieldError(DeviceField.MAC_ADDRESS, FieldIssue.INVALID_MAC)
        }
        when {
            draft.password.isEmpty() -> errors += FieldError(DeviceField.PASSWORD, FieldIssue.REQUIRED)
            !alarmPasswordPattern.matches(draft.password) ->
                errors += FieldError(DeviceField.PASSWORD, FieldIssue.INVALID_PASSWORD)
        }
        return draft.copy(name = draft.name.trim(), macAddress = mac)
    }

    private fun validateVideo(
        draft: DeviceDraft.Video,
        errors: MutableList<FieldError>,
    ): DeviceDraft {
        val serial = draft.serial.trim()
        when {
            serial.isEmpty() -> errors += FieldError(DeviceField.SERIAL, FieldIssue.REQUIRED)
            serial.length != SERIAL_LENGTH -> errors += FieldError(DeviceField.SERIAL, FieldIssue.INVALID_SERIAL)
        }
        if (draft.username.isBlank()) errors += FieldError(DeviceField.USERNAME, FieldIssue.REQUIRED)
        if (draft.password.isEmpty()) errors += FieldError(DeviceField.PASSWORD, FieldIssue.REQUIRED)
        return draft.copy(
            name = draft.name.trim(),
            serial = serial,
            username = draft.username.trim(),
        )
    }
}
