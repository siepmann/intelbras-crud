package org.siepmann.intelbrasdevices.features.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.dashboard.repository.DeviceListing
import org.siepmann.intelbrasdevices.models.DeviceError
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
    private var refreshJob: Job? = null
    private var hasAppeared = false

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
        viewModelScope.launch {
            listing.observeReconnections().collect {
                // Um refresh em andamento pode ter começado sem rede; o da reconexão vem depois dele.
                refreshJob?.join()
                refresh(isSilent = true)
            }
        }
        refresh()
    }

    /** A primeira exibição já é coberta pelo refresh inicial; cada retorno à tela atualiza de novo, sem indicador. */
    fun onAppear(): Job? {
        if (hasAppeared) return refresh(isSilent = true)
        hasAppeared = true
        return null
    }

    fun refresh(isSilent: Boolean = false): Job? {
        if (refreshJob?.isActive == true) {
            // Puxar durante um refresh silencioso passa a mostrar o indicador.
            if (!isSilent) mutableState.update { it.copy(isSilentRefresh = false) }
            return null
        }
        // No refresh silencioso a mensagem anterior fica na tela até sair o resultado.
        mutableState.update {
            it.copy(isSyncing = true, isSilentRefresh = isSilent, syncError = it.syncError.takeIf { _ -> isSilent })
        }

        val job =
            viewModelScope.launch {
                val error =
                    try {
                        listing.refresh()
                        null
                    } catch (e: DeviceError) {
                        UserMessage.text(e, texts)
                    }
                mutableState.update { it.copy(isSyncing = false, syncError = error) }
            }
        refreshJob = job
        return job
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
