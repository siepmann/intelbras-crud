package org.siepmann.intelbrasdevices.ui.feedback

import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceField

/** Traduz os erros do módulo compartilhado para mensagens em português. */
object UserMessage {
    fun text(
        error: Throwable,
        texts: Texts,
    ): String =
        when (error) {
            is DeviceError.Network -> texts.get(R.string.error_network)
            is DeviceError.Timeout -> texts.get(R.string.error_timeout)
            is DeviceError.Unauthorized -> texts.get(R.string.error_unauthorized)
            is DeviceError.NotFound -> texts.get(R.string.common_not_found)
            is DeviceError.Conflict -> texts.get(conflictText(error.field))
            else -> texts.get(R.string.error_unknown)
        }

    private fun conflictText(field: DeviceField?): Int =
        when (field) {
            DeviceField.MAC_ADDRESS -> R.string.error_conflict_mac
            DeviceField.SERIAL -> R.string.error_conflict_serial
            else -> R.string.error_conflict
        }
}
