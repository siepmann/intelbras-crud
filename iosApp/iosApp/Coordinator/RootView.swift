import SwiftUI

struct RootView: View {
    @ObservedObject var coordinator: AppCoordinator

    var body: some View {
        NavigationStack(path: $coordinator.path) {
            DashboardView(viewModel: coordinator.dashboardViewModel)
                .navigationDestination(for: AppRoute.self) { route in
                    switch route {
                    case .addDevice:
                        DeviceFormScreen(viewModel: coordinator.makeDeviceFormViewModel())
                    case .editDevice(let id):
                        DeviceFormScreen(viewModel: coordinator.makeDeviceFormViewModel(mode: .edit(id: id)))
                    case .details(let id):
                        DeviceDetailsScreen(viewModel: coordinator.makeDeviceDetailsViewModel(id: id))
                    }
                }
        }
        .tint(AppColor.primary)
        .feedbackOverlay(coordinator.feedback)
        .dynamicTypeSize(...DynamicTypeSize.xxLarge)
    }
}

/// Cria o coordinator só quando a tela real é exibida, depois de o Koin iniciar.
struct LiveRootView: View {
    @StateObject private var coordinator = AppCoordinator()

    var body: some View {
        RootView(coordinator: coordinator)
    }
}
