package org.siepmann.intelbrasdevices.ui.feedback

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.models.DeviceError
import org.siepmann.intelbrasdevices.models.DeviceField
import org.siepmann.intelbrasdevices.repository.WriteOutcome

@RunWith(RobolectricTestRunner::class)
class FeedbackTest {
    private val texts = ContextTexts(ApplicationProvider.getApplicationContext())

    @Test
    fun userMessage_forEachDeviceError_shouldBeLocalized() {
        assertEquals("Sem conexão com a internet.", UserMessage.text(DeviceError.Network(), texts))
        assertEquals("O servidor demorou para responder.", UserMessage.text(DeviceError.Timeout(), texts))
        assertEquals("Token de acesso inválido.", UserMessage.text(DeviceError.Unauthorized(), texts))
        assertEquals("Dispositivo não encontrado.", UserMessage.text(DeviceError.NotFound(), texts))
        assertEquals("Ocorreu um erro inesperado.", UserMessage.text(DeviceError.Unknown(), texts))
    }

    @Test
    fun userMessage_forConflict_shouldNameTheDuplicatedField() {
        assertEquals(
            "Já existe um dispositivo com esse MAC Address.",
            UserMessage.text(DeviceError.Conflict(DeviceField.MAC_ADDRESS), texts),
        )
        assertEquals(
            "Já existe um dispositivo com esse número de série.",
            UserMessage.text(DeviceError.Conflict(DeviceField.SERIAL), texts),
        )
        assertEquals(
            "Já existe um dispositivo com esse identificador.",
            UserMessage.text(DeviceError.Conflict(null), texts),
        )
    }

    @Test
    fun userMessage_forForeignError_shouldBeGeneric() {
        assertEquals("Ocorreu um erro inesperado.", UserMessage.text(IllegalStateException("interno"), texts))
    }

    @Test
    fun writeOutcome_synced_shouldReturnDoneMessage() {
        val message = WriteOutcome.SYNCED.feedback(R.string.form_created, R.string.sync_saved_offline, texts)
        assertEquals("Dispositivo adicionado.", message.text)
        assertEquals(FeedbackMessage.Style.Success, message.style)
    }

    @Test
    fun writeOutcome_queued_shouldWarnThatItWillBeSentLater() {
        val message = WriteOutcome.QUEUED.feedback(R.string.form_created, R.string.sync_saved_offline, texts)
        assertEquals("Salvo offline. Será enviado quando houver conexão.", message.text)
        assertEquals(FeedbackMessage.Style.Success, message.style)
    }

    @Test
    fun center_show_shouldExposeMessageUntilDismissed() {
        val sut = FeedbackCenter()
        val message = FeedbackMessage.success("Ok")
        sut.show(message)
        assertEquals(message, sut.current.value)
        sut.dismiss(message)
        assertNull(sut.current.value)
    }

    @Test
    fun center_dismiss_withStaleMessage_shouldKeepTheNewerOne() {
        val sut = FeedbackCenter()
        val old = FeedbackMessage.success("Antigo")
        val new = FeedbackMessage.error("Novo")
        sut.show(old)
        sut.show(new)
        sut.dismiss(old)
        assertEquals(new, sut.current.value)
    }
}
