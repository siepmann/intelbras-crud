package org.siepmann.intelbrasdevices.models

object DeviceValidator {
    private const val MAC_LENGTH = 12
    const val SERIAL_LENGTH = 13
    private val macSeparators = Regex("[:\\-]")
    private val macPattern = Regex("^[0-9A-F]{$MAC_LENGTH}$")
    private val alarmPasswordPattern = Regex("^(\\d{4}|\\d{6})$")

    fun validate(draft: DeviceDraft): ValidationResult {
        val normalized = normalize(draft)
        val errors = mutableListOf<FieldError>()
        if (normalized.name.isEmpty()) errors += FieldError(DeviceField.NAME, FieldIssue.REQUIRED)
        when (normalized) {
            is DeviceDraft.Alarm -> validateAlarm(normalized, errors)
            is DeviceDraft.Video -> validateVideo(normalized, errors)
        }
        return if (errors.isEmpty()) ValidationResult.Valid(normalized) else ValidationResult.Invalid(errors)
    }

    /** Apara os textos e padroniza o MAC; é a forma enviada à API e salva no aparelho. A senha não muda. */
    fun normalize(draft: DeviceDraft): DeviceDraft =
        when (draft) {
            is DeviceDraft.Alarm -> draft.copy(name = draft.name.trim(), macAddress = normalizeMac(draft.macAddress))
            is DeviceDraft.Video ->
                draft.copy(name = draft.name.trim(), serial = draft.serial.trim(), username = draft.username.trim())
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
    ) {
        when {
            draft.macAddress.isEmpty() -> errors += FieldError(DeviceField.MAC_ADDRESS, FieldIssue.REQUIRED)
            !macPattern.matches(draft.macAddress) ->
                errors += FieldError(DeviceField.MAC_ADDRESS, FieldIssue.INVALID_MAC)
        }
        when {
            draft.password.isEmpty() -> errors += FieldError(DeviceField.PASSWORD, FieldIssue.REQUIRED)
            !alarmPasswordPattern.matches(draft.password) ->
                errors += FieldError(DeviceField.PASSWORD, FieldIssue.INVALID_PASSWORD)
        }
    }

    private fun validateVideo(
        draft: DeviceDraft.Video,
        errors: MutableList<FieldError>,
    ) {
        when {
            draft.serial.isEmpty() -> errors += FieldError(DeviceField.SERIAL, FieldIssue.REQUIRED)
            draft.serial.length != SERIAL_LENGTH ->
                errors += FieldError(DeviceField.SERIAL, FieldIssue.INVALID_SERIAL)
        }
        if (draft.username.isEmpty()) errors += FieldError(DeviceField.USERNAME, FieldIssue.REQUIRED)
        if (draft.password.isEmpty()) errors += FieldError(DeviceField.PASSWORD, FieldIssue.REQUIRED)
    }
}
