package org.siepmann.intelbrasdevices.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import org.siepmann.intelbrasdevices.R

/** Tipo de dispositivo na camada de UI, independente do módulo compartilhado. */
enum class DeviceKind(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val titleRes: Int,
) {
    Alarm(R.drawable.ic_alarm, R.string.kind_alarm),
    Video(R.drawable.ic_camera, R.string.kind_video),
}
