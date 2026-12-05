package org.siepmann.intelbrasdevices.ui.feedback

import androidx.annotation.StringRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.repository.WriteOutcome
import java.util.UUID

/** Mensagem curta mostrada ao usuário depois de uma operação (sucesso ou erro). */
data class FeedbackMessage(
    val text: String,
    val style: Style,
    val id: String = UUID.randomUUID().toString(),
) {
    enum class Style { Success, Error }

    companion object {
        fun success(text: String) = FeedbackMessage(text, Style.Success)

        fun error(text: String) = FeedbackMessage(text, Style.Error)

        fun error(
            error: Throwable,
            texts: Texts,
        ) = error(UserMessage.text(error, texts))
    }
}

/** Escritas na fila não foram "concluídas" de fato; o aviso diz que serão enviadas depois. */
fun WriteOutcome.feedback(
    @StringRes done: Int,
    @StringRes offline: Int,
    texts: Texts,
): FeedbackMessage =
    when (this) {
        WriteOutcome.SYNCED -> FeedbackMessage.success(texts.get(done))
        WriteOutcome.QUEUED ->
            FeedbackMessage.success("${texts.get(offline)} ${texts.get(R.string.sync_will_be_sent)}")
    }

/** Fila de uma mensagem só: cada uma é exibida uma vez e a mais nova substitui a anterior. */
class FeedbackCenter {
    private val state = MutableStateFlow<FeedbackMessage?>(null)
    val current: StateFlow<FeedbackMessage?> = state

    fun show(message: FeedbackMessage) {
        state.value = message
    }

    /** Só remove a mensagem indicada; um aviso mais novo não é apagado pelo temporizador do anterior. */
    fun dismiss(message: FeedbackMessage) {
        state.compareAndSet(message, null)
    }
}
