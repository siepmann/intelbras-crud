package org.siepmann.intelbrasdevices.features.details.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.siepmann.intelbrasdevices.R
import org.siepmann.intelbrasdevices.features.details.repository.DeviceDetailsService
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackMessage
import org.siepmann.intelbrasdevices.ui.feedback.Texts

sealed interface DeviceDetailsState {
    data object Loading : DeviceDetailsState

    data class Content(
        val model: DeviceDetailsModel,
    ) : DeviceDetailsState

    data object NotFound : DeviceDetailsState
}

class DeviceDetailsViewModel(
    id: String,
    service: DeviceDetailsService,
    private val texts: Texts,
    private val copy: (String) -> Unit = {},
    private val onFeedback: (FeedbackMessage) -> Unit = {},
    private val onBack: () -> Unit = {},
) : ViewModel() {
    private val mutableState = MutableStateFlow<DeviceDetailsState>(DeviceDetailsState.Loading)
    val state: StateFlow<DeviceDetailsState> = mutableState

    init {
        // Acompanha o banco local: uma edição ou remoção reflete na tela aberta.
        viewModelScope.launch {
            service.observeDevice(id).collect { model ->
                mutableState.value =
                    if (model == null) DeviceDetailsState.NotFound else DeviceDetailsState.Content(model)
            }
        }
    }

    fun copyValue(row: DeviceDetailRow) {
        copy(row.value)
        onFeedback(FeedbackMessage.success(texts.get(R.string.details_copied, row.label)))
    }

    fun back() = onBack()
}
