import SwiftUI

struct RootView: View {
    @ObservedObject var coordinator: AppCoordinator

    var body: some View {
        NavigationStack(path: $coordinator.path) {
            DashboardView(viewModel: coordinator.dashboardViewModel)
        }
        .tint(AppColor.primary)
    }
}
