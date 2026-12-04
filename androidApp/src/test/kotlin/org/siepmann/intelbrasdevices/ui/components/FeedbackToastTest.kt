package org.siepmann.intelbrasdevices.ui.components

import org.junit.Test
import org.siepmann.intelbrasdevices.testing.SnapshotTest
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackToast

class FeedbackToastTest : SnapshotTest() {
    @Test
    fun withSuccess_shouldMatchSnapshot() =
        snapshot("success") { FeedbackToast(FeedbackMessage.success("Dispositivo adicionado.")) }

    @Test
    fun withError_shouldMatchSnapshot() =
        snapshot("error") { FeedbackToast(FeedbackMessage.error("Sem conexão com a internet.")) }
}
