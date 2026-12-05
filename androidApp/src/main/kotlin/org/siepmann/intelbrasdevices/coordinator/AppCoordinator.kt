package org.siepmann.intelbrasdevices.coordinator

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.viewModelFactory
import org.siepmann.intelbrasdevices.features.dashboard.repository.DeviceListing
import org.siepmann.intelbrasdevices.features.dashboard.viewmodel.DashboardViewModel
import org.siepmann.intelbrasdevices.features.details.repository.DeviceDetailsService
import org.siepmann.intelbrasdevices.features.details.viewmodel.DeviceDetailsViewModel
import org.siepmann.intelbrasdevices.features.form.repository.DeviceFormService
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormMode
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormViewModel
import org.siepmann.intelbrasdevices.ui.components.DeviceAction
import org.siepmann.intelbrasdevices.ui.components.DeviceRowModel
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackCenter
import org.siepmann.intelbrasdevices.ui.feedback.Texts

/** Rotas empilhadas sobre o dashboard. */
sealed interface AppRoute {
    data object AddDevice : AppRoute

    data class EditDevice(
        val id: String,
    ) : AppRoute

    data class Details(
        val id: String,
    ) : AppRoute
}

/** Dono da navegação e da criação dos ViewModels. */
class AppCoordinator(
    listing: DeviceListing,
    private val texts: Texts,
    private val formService: () -> DeviceFormService,
    private val detailsService: () -> DeviceDetailsService,
    private val copy: (String) -> Unit = {},
) : ViewModel() {
    val path = mutableStateListOf<AppRoute>()
    val feedback = FeedbackCenter()

    val dashboardViewModel =
        DashboardViewModel(
            listing = listing,
            texts = texts,
            onFeedback = feedback::show,
            onAction = ::handle,
            onAdd = { path.add(AppRoute.AddDevice) },
        )

    private val stores = mutableMapOf<AppRoute, ViewModelStore>()

    fun makeDeviceFormViewModel(mode: DeviceFormMode = DeviceFormMode.Create) =
        DeviceFormViewModel(
            service = formService(),
            texts = texts,
            mode = mode,
            onFeedback = feedback::show,
            onSaved = ::pop,
            onCancel = ::pop,
        )

    fun makeDeviceDetailsViewModel(id: String) =
        DeviceDetailsViewModel(
            id = id,
            service = detailsService(),
            texts = texts,
            copy = copy,
            onFeedback = feedback::show,
            onBack = ::pop,
        )

    /** Mantém o ViewModel da rota vivo (inclusive em rotação) até ela sair da pilha. */
    inline fun <reified T : ViewModel> screenModel(
        route: AppRoute,
        crossinline create: () -> T,
    ): T = screenModel(route, T::class.java) { create() }

    fun <T : ViewModel> screenModel(
        route: AppRoute,
        type: Class<T>,
        create: () -> T,
    ): T {
        val store = stores.getOrPut(route) { ViewModelStore() }
        val factory = viewModelFactory { addInitializer(type.kotlin) { create() } }
        return ViewModelProvider.create(store, factory)[type]
    }

    fun pop() {
        val route = path.removeLastOrNull() ?: return
        stores.remove(route)?.clear()
    }

    override fun onCleared() {
        stores.values.forEach { it.clear() }
        stores.clear()
    }

    /** Excluir é tratado pelo próprio dashboard (confirmação); aqui ficam as ações que navegam. */
    private fun handle(
        action: DeviceAction,
        device: DeviceRowModel,
    ) {
        when (action) {
            DeviceAction.Edit -> path.add(AppRoute.EditDevice(device.id))
            DeviceAction.Info -> path.add(AppRoute.Details(device.id))
            DeviceAction.ToggleFavorite,
            DeviceAction.Delete,
            DeviceAction.RetrySync,
            DeviceAction.DiscardChanges,
            -> Unit
        }
    }
}
