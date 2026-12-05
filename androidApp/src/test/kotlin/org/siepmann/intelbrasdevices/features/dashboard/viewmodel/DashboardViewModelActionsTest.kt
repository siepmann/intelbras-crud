package org.siepmann.intelbrasdevices.features.dashboard.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import org.siepmann.intelbrasdevices.ui.components.DeviceAction
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.components.DeviceSyncState
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage
import org.siepmann.intelbrasdevices.ui.feedback.feedback

class DashboardViewModelActionsTest : DashboardViewModelTestBase() {
    @Test
    fun showActions_shouldExposeTargetAndDismissClearsIt() {
        val sut = makeSut()

        sut.showActions(device)
        assertEquals(device, sut.uiState.value.actionsTarget)

        sut.dismissActions()
        assertNull(sut.uiState.value.actionsTarget)
    }

    @Test
    fun perform_shouldCloseSheetAndForwardActionWithDevice() {
        val sut = makeSut()
        sut.showActions(device)

        sut.perform(DeviceAction.Edit)

        assertNull(sut.uiState.value.actionsTarget)
        assertEquals(listOf(DeviceAction.Edit to device), actions)
    }

    @Test
    fun perform_withoutTarget_shouldDoNothing() {
        val sut = makeSut()

        sut.perform(DeviceAction.Edit)

        assertTrue(actions.isEmpty())
    }

    @Test
    fun toggleFavorite_whenNotFavorite_shouldSaveAsFavoriteAndOpenFavorites() {
        val sut = makeSut()

        sut.toggleFavorite(device)
        idle()

        assertEquals(listOf("1" to true), listing.favoriteCalls)
        assertEquals(DeviceFilterOption.Favorites, sut.uiState.value.criteria.filter)
    }

    @Test
    fun toggleFavorite_whenFavorite_shouldRemoveFromFavoritesAndOpenAll() {
        val sut = makeSut()

        sut.toggleFavorite(device.copy(id = "2", isFavorite = true))
        idle()

        assertEquals(listOf("2" to false), listing.favoriteCalls)
        assertEquals(DeviceFilterOption.All, sut.uiState.value.criteria.filter)
    }

    @Test
    fun toggleFavorite_whenSaveFails_shouldReportErrorAndKeepFilter() {
        listing.favoriteError = networkError
        val sut = makeSut()
        sut.select(DeviceFilterOption.Video)

        sut.toggleFavorite(device)
        idle()

        assertEquals(listOf(FeedbackMessage.Style.Error), feedback.map { it.style })
        assertEquals(listOf("Sem conexão com a internet."), feedback.map { it.text })
        assertEquals(DeviceFilterOption.Video, sut.uiState.value.criteria.filter)
    }

    @Test
    fun perform_toggleFavorite_shouldSaveAndNotForwardToNavigation() {
        val sut = makeSut()
        sut.showActions(device)

        sut.perform(DeviceAction.ToggleFavorite)
        idle()

        assertEquals(listOf("1" to true), listing.favoriteCalls)
        assertTrue(actions.isEmpty())
        assertNull(sut.uiState.value.actionsTarget)
    }

    @Test
    fun perform_delete_shouldAskConfirmationWithoutDeletingOrForwarding() {
        val sut = makeSut()
        sut.showActions(device)

        sut.perform(DeviceAction.Delete)

        assertEquals(device, sut.uiState.value.deleteTarget)
        assertNull(sut.uiState.value.actionsTarget)
        assertTrue(listing.deleteCalls.isEmpty())
        assertTrue(actions.isEmpty())
    }

    @Test
    fun cancelDelete_shouldDismissDialogWithoutDeleting() {
        val sut = makeSut()
        sut.showActions(device)
        sut.perform(DeviceAction.Delete)

        sut.cancelDelete()

        assertNull(sut.uiState.value.deleteTarget)
        assertTrue(listing.deleteCalls.isEmpty())
    }

    @Test
    fun confirmDelete_shouldDeleteByIdAndKindAndDismiss() {
        val sut = makeSut()
        sut.showActions(device)
        sut.perform(DeviceAction.Delete)

        sut.confirmDelete()
        idle()

        assertEquals(listOf("1" to DeviceKind.Alarm), listing.deleteCalls)
        assertNull(sut.uiState.value.deleteTarget)
        assertEquals(false, sut.uiState.value.isDeleting)
        assertEquals(listOf("Dispositivo removido."), feedback.map { it.text })
        assertEquals(listOf(FeedbackMessage.Style.Success), feedback.map { it.style })
    }

    @Test
    fun confirmDelete_whenItFails_shouldReportErrorAndCloseDialog() {
        listing.deleteError = networkError
        val sut = makeSut()
        sut.showActions(device)
        sut.perform(DeviceAction.Delete)

        sut.confirmDelete()
        idle()

        assertEquals(listOf("Sem conexão com a internet."), feedback.map { it.text })
        assertEquals(listOf(FeedbackMessage.Style.Error), feedback.map { it.style })
        assertNull(sut.uiState.value.deleteTarget)
        assertEquals(false, sut.uiState.value.isDeleting)
    }

    @Test
    fun confirmDelete_whenQueued_shouldWarnItWillBeSentLater() {
        listing.deleteResult = WriteOutcome.QUEUED
        val sut = makeSut()
        sut.showActions(device)
        sut.perform(DeviceAction.Delete)

        sut.confirmDelete()
        idle()

        assertEquals(
            listOf("Removido offline. Será enviado quando houver conexão."),
            feedback.map { it.text },
        )
    }

    @Test
    fun confirmDelete_withoutTarget_shouldDoNothing() {
        val sut = makeSut()

        sut.confirmDelete()
        idle()

        assertTrue(listing.deleteCalls.isEmpty())
    }

    @Test
    fun add_shouldNotifyNavigation() {
        var added = 0
        val sut = makeSut(onAdd = { added++ })

        sut.add()

        assertEquals(1, added)
    }

    @Test
    fun perform_retrySync_shouldRetryDeviceAndNotForward() {
        val sut = makeSut()
        sut.showActions(device)

        sut.perform(DeviceAction.RetrySync)
        idle()

        assertEquals(listOf("1"), listing.retryCalls)
        assertNull(sut.uiState.value.actionsTarget)
        assertTrue(actions.isEmpty())
    }

    @Test
    fun perform_discardChanges_shouldDiscardDevice() {
        val sut = makeSut()
        sut.showActions(device)

        sut.perform(DeviceAction.DiscardChanges)
        idle()

        assertEquals(listOf("1"), listing.discardCalls)
    }

    @Test
    fun availableActions_forFailedDevice_shouldOfferRetryAndDiscard() {
        val failed: DeviceRowModel = device.copy(syncState = DeviceSyncState.Failed)

        assertEquals(
            listOf(
                DeviceAction.Info,
                DeviceAction.Edit,
                DeviceAction.RetrySync,
                DeviceAction.DiscardChanges,
                DeviceAction.ToggleFavorite,
                DeviceAction.Delete,
            ),
            DeviceAction.availableFor(failed),
        )
        assertEquals(
            listOf(DeviceAction.Info, DeviceAction.Edit, DeviceAction.ToggleFavorite, DeviceAction.Delete),
            DeviceAction.availableFor(device),
        )
    }
}
