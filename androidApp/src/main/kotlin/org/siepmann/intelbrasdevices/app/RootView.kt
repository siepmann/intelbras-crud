package org.siepmann.intelbrasdevices.app

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import org.siepmann.intelbrasdevices.features.dashboard.DashboardScreen
import org.siepmann.intelbrasdevices.features.details.DeviceDetailsScreen
import org.siepmann.intelbrasdevices.features.form.DeviceFormMode
import org.siepmann.intelbrasdevices.features.form.DeviceFormScreen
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
