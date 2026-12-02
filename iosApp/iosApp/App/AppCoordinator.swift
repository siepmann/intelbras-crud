import SwiftUI

/// Rotas empilhadas sobre o dashboard; ganham casos a cada feature (detalhes, formulário).
enum AppRoute: Hashable {}

/// Dono da navegação e da criação dos ViewModels.
@MainActor
final class AppCoordinator: ObservableObject {
    @Published var path: [AppRoute] = []

    let dashboardViewModel: DashboardViewModel

    init(listing: DeviceListing = SharedDeviceListing()) {
        dashboardViewModel = DashboardViewModel(listing: listing)
    }
}
