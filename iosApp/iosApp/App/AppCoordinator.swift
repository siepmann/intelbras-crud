import SwiftUI

/// Rotas empilhadas sobre o dashboard; ganham casos a cada feature (detalhes, edição).
enum AppRoute: Hashable {
    case addDevice
}

/// Dono da navegação e da criação dos ViewModels.
@MainActor
final class AppCoordinator: ObservableObject {
    @Published var path: [AppRoute] = []

    private(set) lazy var dashboardViewModel = DashboardViewModel(
        listing: listing,
        onAction: { [weak self] action, device in self?.handle(action, for: device) },
        onAdd: { [weak self] in self?.path.append(.addDevice) }
    )

    private let listing: DeviceListing
    private let formService: () -> DeviceFormService

    init(
        listing: DeviceListing = SharedDeviceListing(),
        formService: @escaping () -> DeviceFormService = { SharedDeviceFormService() }
    ) {
        self.listing = listing
        self.formService = formService
    }

    func makeDeviceFormViewModel() -> DeviceFormViewModel {
        DeviceFormViewModel(
            service: formService(),
            onSaved: { [weak self] in self?.path.removeLast() },
            onCancel: { [weak self] in self?.path.removeLast() }
        )
    }

    /// Info, editar e excluir ganham destino nas features F6 a F8.
    private func handle(_ action: DeviceAction, for device: DeviceRowModel) {}
}
