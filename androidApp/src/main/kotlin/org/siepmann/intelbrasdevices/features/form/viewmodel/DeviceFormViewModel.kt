package org.siepmann.intelbrasdevices.features.form.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.form.repository.DeviceFormService
import org.siepmann.intelbrasdevices.ui.components.DeviceKind
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage
import org.siepmann.intelbrasdevices.ui.feedback.Texts
import org.siepmann.intelbrasdevices.ui.feedback.feedback

data class DeviceFormUiState(
    val input: DeviceFormInput = DeviceFormInput(),
    val isPasswordVisible: Boolean = false,
    val issues: Map<DeviceFormField, DeviceFormIssue> = emptyMap(),
    val submitError: String? = null,
    val isSaving: Boolean = false,
    val isLoading: Boolean = false,
)

class DeviceFormViewModel(
    private val service: DeviceFormService,
    private val texts: Texts,
    val mode: DeviceFormMode = DeviceFormMode.Create,
    private val onFeedback: (FeedbackMessage) -> Unit = {},
    private val onSaved: () -> Unit = {},
    private val onCancel: () -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow(DeviceFormUiState())
    val uiState: StateFlow<DeviceFormUiState> = mutableState

    private var original: DeviceFormInput? = null

    val isEditing: Boolean get() = mode != DeviceFormMode.Create

    val title: String
        get() = texts.get(if (isEditing) R.string.form_edit_device else R.string.form_new_device)

    fun errorMessage(field: DeviceFormField): String? =
        mutableState.value.issues[field]?.let { texts.get(it.messageRes(field)) }

    fun cancel() = onCancel()

    fun setPasswordVisible(visible: Boolean) = mutableState.update { it.copy(isPasswordVisible = visible) }

    /** Aplica a edição, limita a senha e remove só os erros dos campos alterados. */
    fun updateInput(transform: (DeviceFormInput) -> DeviceFormInput) {
        mutableState.update { state ->
            val old = state.input
            val edited = transform(old)
            // Na criação, trocar o tipo começa um formulário vazio; na edição o load() precisa manter os dados.
            val startsOver = !isEditing && old.kind != edited.kind
            val new = limitPassword(if (startsOver) DeviceFormInput(kind = edited.kind) else edited)
            state.copy(
                input = new,
                issues = clearEditedIssues(state, old, new),
                submitError = clearedError(state, old, new),
            )
        }
    }

    /** No modo de edição, preenche o formulário com o dispositivo atual. */
    fun load(): Job? {
        val id = (mode as? DeviceFormMode.Edit)?.id?.takeIf { original == null } ?: return null
        return viewModelScope.launch {
            mutableState.update { it.copy(isLoading = true) }
            try {
                val loaded = service.load(id)
                original = loaded
                updateInput { loaded }
            } catch (e: DeviceFormError.Failure) {
                mutableState.update { it.copy(submitError = e.message) }
            } finally {
                mutableState.update { it.copy(isLoading = false) }
            }
        }
    }

    /** Valida antes de enviar; erros de campo bloqueiam o envio e só o que a API recusar vira erro geral. */
    fun submit(): Job? {
        val current = mutableState.value
        if (!canSubmit(current)) return null
        val found = service.validate(current.input)
        mutableState.update { it.copy(submitError = null, issues = found) }
        return when {
            found.isNotEmpty() -> null
            current.input == original -> {
                onSaved()
                null
            }
            else -> viewModelScope.launch { save(current.input) }
        }
    }

    private fun canSubmit(state: DeviceFormUiState): Boolean {
        val isBusy = state.isSaving || state.isLoading
        return !isBusy && (!isEditing || original != null)
    }

    private suspend fun save(input: DeviceFormInput) {
        mutableState.update { it.copy(isSaving = true) }
        try {
            val outcome =
                when (val current = mode) {
                    DeviceFormMode.Create -> service.create(input)
                    is DeviceFormMode.Edit -> service.update(current.id, input)
                }
            onFeedback(
                outcome.feedback(
                    done = if (isEditing) R.string.form_updated else R.string.form_created,
                    offline = R.string.sync_saved_offline,
                    texts = texts,
                ),
            )
            onSaved()
        } catch (e: DeviceFormError.Conflict) {
            mutableState.update { it.copy(issues = mapOf(e.field to DeviceFormIssue.Duplicate)) }
        } catch (e: DeviceFormError.Failure) {
            mutableState.update { it.copy(submitError = e.message) }
        } finally {
            mutableState.update { it.copy(isSaving = false) }
        }
    }

    /** Alarme: só dígitos, até 6. Vídeo: qualquer caractere, até 16. Digitar além do limite é ignorado. */
    private fun limitPassword(input: DeviceFormInput): DeviceFormInput {
        val limited =
            when (input.kind) {
                DeviceKind.Alarm -> input.password.filter { it in '0'..'9' }.take(ALARM_PASSWORD_MAX_LENGTH)
                DeviceKind.Video -> input.password.take(VIDEO_PASSWORD_MAX_LENGTH)
            }
        return input.copy(password = limited)
    }

    /** Corrigir um campo remove só o erro dele; trocar o tipo descarta erros dos campos que somem. */
    private fun clearEditedIssues(
        state: DeviceFormUiState,
        old: DeviceFormInput,
        new: DeviceFormInput,
    ): Map<DeviceFormField, DeviceFormIssue> {
        if (old.kind != new.kind) return emptyMap()
        val edited =
            buildSet {
                if (old.name != new.name) add(DeviceFormField.Name)
                if (old.macAddress != new.macAddress) add(DeviceFormField.MacAddress)
                if (old.serial != new.serial) add(DeviceFormField.Serial)
                if (old.username != new.username) add(DeviceFormField.Username)
                if (old.password != new.password) add(DeviceFormField.Password)
            }
        return state.issues - edited
    }

    private fun clearedError(
        state: DeviceFormUiState,
        old: DeviceFormInput,
        new: DeviceFormInput,
    ): String? = if (old.kind != new.kind) null else state.submitError

    companion object {
        const val ALARM_PASSWORD_MAX_LENGTH = 6
        const val VIDEO_PASSWORD_MAX_LENGTH = 16
    }
}
