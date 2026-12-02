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
                    }
                }
        }
        .tint(AppColor.primary)
    }
}

/// Cria o coordinator só quando a tela real é exibida, depois de o Koin iniciar.
struct LiveRootView: View {
    @StateObject private var coordinator = AppCoordinator()

    var body: some View {
        RootView(coordinator: coordinator)
    }
}
