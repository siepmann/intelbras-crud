package org.siepmann.intelbrasdevices.ui.components

import androidx.annotation.StringRes
import org.siepmann.intelbrasdevices.R

enum class DeviceFilterOption(
    @param:StringRes val titleRes: Int,
) {
    All(R.string.filter_all),
    Favorites(R.string.filter_favorites),
    Video(R.string.filter_video),
    Alarm(R.string.filter_alarm),
}
