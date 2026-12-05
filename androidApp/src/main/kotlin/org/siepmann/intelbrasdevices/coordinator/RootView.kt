package org.siepmann.intelbrasdevices.coordinator

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import org.siepmann.intelbrasdevices.features.dashboard.view.DashboardScreen
import org.siepmann.intelbrasdevices.features.details.view.DeviceDetailsScreen
import org.siepmann.intelbrasdevices.features.form.view.DeviceFormScreen
import org.siepmann.intelbrasdevices.features.form.viewmodel.DeviceFormMode
import org.siepmann.intelbrasdevices.ui.feedback.FeedbackHost
import org.siepmann.intelbrasdevices.ui.theme.AppTheme

@Composable
fun RootView(coordinator: AppCoordinator) {
    AppTheme {
        FeedbackHost(coordinator.feedback) {
            val route = coordinator.path.lastOrNull()
            BackHandler(enabled = route != null, onBack = coordinator::pop)
            when (route) {
                null -> DashboardScreen(coordinator.dashboardViewModel)
                AppRoute.AddDevice ->
                    DeviceFormScreen(coordinator.screenModel(route) { coordinator.makeDeviceFormViewModel() })

                is AppRoute.EditDevice ->
                    DeviceFormScreen(
                        coordinator.screenModel(route) {
                            coordinator.makeDeviceFormViewModel(DeviceFormMode.Edit(route.id))
                        },
                    )

                is AppRoute.Details ->
                    DeviceDetailsScreen(
                        coordinator.screenModel(route) { coordinator.makeDeviceDetailsViewModel(route.id) },
                    )
            }
        }
    }
}
