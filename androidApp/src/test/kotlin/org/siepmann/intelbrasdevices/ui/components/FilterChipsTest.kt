package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing

class FilterChipsTest : SnapshotTest() {
    private fun chips(selection: DeviceFilterOption) =
        snapshot(selection.name.lowercase()) { FilterChips(selection, {}, Modifier.padding(AppSpacing.lg)) }

    @Test
    fun withAllSelected_shouldMatchSnapshot() = chips(DeviceFilterOption.All)

    @Test
    fun withFavoritesSelected_shouldMatchSnapshot() = chips(DeviceFilterOption.Favorites)

    @Test
    fun withVideoSelected_shouldMatchSnapshot() = chips(DeviceFilterOption.Video)

    @Test
    fun withAlarmSelected_shouldMatchSnapshot() = chips(DeviceFilterOption.Alarm)
}
