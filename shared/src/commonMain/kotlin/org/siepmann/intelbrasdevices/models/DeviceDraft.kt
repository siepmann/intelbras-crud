package org.siepmann.intelbrasdevices.models

/** Dados digitados no formulário, ainda sem `id` e sem validação. */
sealed interface DeviceDraft {
    val name: String
    val type: DeviceType

    data class Alarm(
        override val name: String,
        val macAddress: String,
        val password: String,
    ) : DeviceDraft {
        override val type: DeviceType get() = DeviceType.ALARM
    }

    data class Video(
        override val name: String,
        val serial: String,
        val username: String,
        val password: String,
    ) : DeviceDraft {
        override val type: DeviceType get() = DeviceType.VIDEO
    }
}

enum class DeviceField { NAME, MAC_ADDRESS, SERIAL, USERNAME, PASSWORD }

enum class FieldIssue { REQUIRED, INVALID_MAC, INVALID_PASSWORD, INVALID_SERIAL }

data class FieldError(
    val field: DeviceField,
    val issue: FieldIssue,
)

sealed interface ValidationResult {
    /** [draft] já vem normalizado (nome aparado, MAC com 12 hex maiúsculos). */
    data class Valid(
        val draft: DeviceDraft,
    ) : ValidationResult

    data class Invalid(
        val errors: List<FieldError>,
    ) : ValidationResult
}
