package org.siepmann.intelbrasdevices.features.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.domain.DeviceError
import org.siepmann.intelbrasdevices.ui.components.DeviceAction
import org.siepmann.intelbrasdevices.ui.components.DeviceFilterOption
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage
import org.siepmann.intelbrasdevices.ui.feedback.Texts
import org.siepmann.intelbrasdevices.ui.feedback.UserMessage
import org.siepmann.intelbrasdevices.ui.feedback.feedback

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val listing: DeviceListing,
    private val texts: Texts,
    private val debounceMillis: Long = DEBOUNCE_MILLIS,
    private val onFeedback: (FeedbackMessage) -> Unit = {},
    private val onAction: (DeviceAction, DeviceRowModel) -> Unit = { _, _ -> },
    private val onAdd: () -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = mutableState

    val state: DashboardState get() = mutableState.value.state

    private var debounceJob: Job? = null

    init {
        // O banco local é observado para os critérios atuais; a observação reinicia quando eles mudam.
        viewModelScope.launch {
            mutableState
                .map { it.criteria }
                .distinctUntilChanged()
                .flatMapLatest { listing.observeDevices(it.query, it.filter) }
                .collect { devices -> mutableState.update { it.copy(devices = devices) } }
        }
        // O contador do cabeçalho é sempre o total salvo, mesmo com busca ou filtro ativos.
        viewModelScope.launch {
            listing.observeTotalCount().collect { count -> mutableState.update { it.copy(totalCount = count) } }
        }
        viewModelScope.launch {
            listing.observeSyncSummary().collect { summary -> mutableState.update { it.copy(syncSummary = summary) } }
        }
        refresh()
    }

    fun refresh(): Job =
        viewModelScope.launch {
            mutableState.update { it.copy(isSyncing = true, syncError = null) }
            val error =
                try {
                    listing.refresh()
                    null
                } catch (e: DeviceError) {
                    UserMessage.text(e, texts)
                }
            mutableState.update { it.copy(isSyncing = false, syncError = error) }
        }

    /** O texto digitado aparece na hora; a consulta só muda depois da pausa na digitação. */
    fun updateSearchText(text: String) {
        mutableState.update { it.copy(searchText = text) }
        debounceJob?.cancel()
        debounceJob =
            viewModelScope.launch {
                delay(debounceMillis)
                mutableState.update { it.copy(criteria = it.criteria.copy(query = text.trim())) }
            }
    }

    fun select(filter: DeviceFilterOption) {
        mutableState.update { it.copy(criteria = it.criteria.copy(filter = filter)) }
    }

    /**
     * Grava só no banco local; a lista se atualiza pela observação.
     * Favoritar leva à aba Favoritos; desfavoritar volta para Todos.
     */
    fun toggleFavorite(device: DeviceRowModel): Job =
        viewModelScope.launch {
            val favorite = !device.isFavorite
            try {
                listing.setFavorite(device.id, favorite)
                select(if (favorite) DeviceFilterOption.Favorites else DeviceFilterOption.All)
            } catch (e: DeviceError) {
                onFeedback(FeedbackMessage.error(e, texts))
            }
        }

    fun add() = onAdd()

    fun showActions(device: DeviceRowModel) {
        mutableState.update { it.copy(actionsTarget = device) }
    }

    fun dismissActions() {
        mutableState.update { it.copy(actionsTarget = null) }
    }

    /** Fecha o menu e entrega a ação ao dono da navegação. */
    fun perform(action: DeviceAction): Job? {
        val device = mutableState.value.actionsTarget ?: return null
        dismissActions()
        return when (action) {
            DeviceAction.ToggleFavorite -> toggleFavorite(device)
            DeviceAction.Delete -> {
                mutableState.update { it.copy(deleteTarget = device) }
                null
            }
            DeviceAction.RetrySync -> viewModelScope.launch { listing.retrySync(device.id) }
            DeviceAction.DiscardChanges -> viewModelScope.launch { listing.discardChanges(device.id) }
            DeviceAction.Info, DeviceAction.Edit -> {
                onAction(action, device)
                null
            }
        }
    }

    fun cancelDelete() {
        if (mutableState.value.isDeleting) return
        mutableState.update { it.copy(deleteTarget = null) }
    }

    /** Remove no servidor e no banco; a lista se atualiza pela observação. Em erro, o dispositivo permanece. */
    fun confirmDelete(): Job? {
        val device = mutableState.value.deleteTarget?.takeUnless { mutableState.value.isDeleting } ?: return null
        mutableState.update { it.copy(isDeleting = true) }
        return viewModelScope.launch {
            try {
                val outcome = listing.delete(device.id, device.kind)
                onFeedback(outcome.feedback(R.string.form_deleted, R.string.sync_removed_offline, texts))
            } catch (e: DeviceError) {
                onFeedback(FeedbackMessage.error(e, texts))
            } finally {
                mutableState.update { it.copy(deleteTarget = null, isDeleting = false) }
            }
        }
    }

    private companion object {
        const val DEBOUNCE_MILLIS = 300L
    }
}
