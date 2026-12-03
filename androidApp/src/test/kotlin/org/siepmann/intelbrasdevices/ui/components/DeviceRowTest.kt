package org.siepmann.intelbrasdevices.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.theme.AppSpacing

class DeviceRowTest : SnapshotTest() {
    private val alarm = DeviceRowModel("1", "Central Sala", "AABBCCDDEEFF", DeviceKind.Alarm, isFavorite = true)
    private val video = DeviceRowModel("2", "Câmera Garagem", "SN-998", DeviceKind.Video, isFavorite = false)

    private fun card(vararg devices: DeviceRowModel) =
        snapshot(devices.joinToString("-") { it.id }) {
            DeviceListCard(devices.toList(), {}, {}, Modifier.padding(AppSpacing.lg))
        }

    @Test
    fun withAlarm_shouldMatchSnapshot() = snapshot("alarm") { DeviceRow(alarm, {}, {}) }

    @Test
    fun withVideo_shouldMatchSnapshot() = snapshot("video") { DeviceRow(video, {}, {}) }

    @Test
    fun withLongName_shouldMatchSnapshot() =
        snapshot("longName") {
            DeviceRow(alarm.copy(name = "Central de alarme do corredor principal do segundo andar"), {}, {})
        }

    @Test
    fun withPendingDevice_shouldShowPendingBadge() =
        snapshot("pending") { DeviceRow(alarm.copy(syncState = DeviceSyncState.Pending), {}, {}) }

    @Test
    fun withFailedDevice_shouldShowFailedBadge() =
        snapshot("failed") { DeviceRow(alarm.copy(syncState = DeviceSyncState.Failed), {}, {}) }

    @Test
    fun listCard_shouldSeparateRowsWithDividers() = card(alarm, video)
}
