package org.siepmann.intelbrasdevices.ui.components

import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest

class ConfirmationDialogTest : SnapshotTest() {
    @Test
    fun withDeleteMessage_shouldMatchSnapshot() =
        snapshot("delete", fullScreen = true) {
            ConfirmationDialog(
                title = "Remover dispositivo?",
                message = "Você tem certeza que deseja remover este dispositivo?",
                onConfirm = {},
                onCancel = {},
            )
        }

    @Test
    fun whenBusy_shouldShowProgressOnConfirm() =
        snapshot("busy", fullScreen = true) {
            ConfirmationDialog(
                title = "Remover dispositivo?",
                message = "Você tem certeza que deseja remover este dispositivo?",
                onConfirm = {},
                onCancel = {},
                isBusy = true,
            )
        }
}
