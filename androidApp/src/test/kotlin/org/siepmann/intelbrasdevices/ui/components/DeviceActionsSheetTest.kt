package org.siepmann.intelbrasdevices.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest

class DeviceActionsSheetTest : SnapshotTest() {
    private val alarm = DeviceRowModel("1", "Central Sala", "AABB", DeviceKind.Alarm, isFavorite = false)

    @Test
    fun withNotFavorite_shouldShowFavoriteAction() = snapshot("notFavorite") { DeviceActionsSheet(alarm, {}) }

    @Test
    fun withFavorite_shouldShowRemoveFavoriteAction() =
        snapshot("favorite") { DeviceActionsSheet(alarm.copy(isFavorite = true), {}) }

    @Test
    fun withFailedDevice_shouldShowRetryAndDiscardActions() =
        snapshot("failed") { DeviceActionsSheet(alarm.copy(syncState = DeviceSyncState.Failed), {}) }

    @Test
    fun availableFor_shouldOfferRetryAndDiscardOnlyWhenFailed() {
        assertEquals(
            listOf(DeviceAction.Info, DeviceAction.Edit, DeviceAction.ToggleFavorite, DeviceAction.Delete),
            DeviceAction.availableFor(alarm.copy(syncState = DeviceSyncState.Pending)),
        )
        assertEquals(
            listOf(
                DeviceAction.Info,
                DeviceAction.Edit,
                DeviceAction.RetrySync,
                DeviceAction.DiscardChanges,
                DeviceAction.ToggleFavorite,
                DeviceAction.Delete,
            ),
            DeviceAction.availableFor(alarm.copy(syncState = DeviceSyncState.Failed)),
        )
    }
}
