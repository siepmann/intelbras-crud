import SwiftUI

/// Rotas empilhadas sobre o dashboard; ganham casos a cada feature (detalhes, edição).
enum AppRoute: Hashable {
    case addDevice
    case editDevice(id: String)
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

    func makeDeviceFormViewModel(mode: DeviceFormMode = .create) -> DeviceFormViewModel {
        DeviceFormViewModel(
            service: formService(),
            mode: mode,
            onSaved: { [weak self] in self?.path.removeLast() },
            onCancel: { [weak self] in self?.path.removeLast() }
        )
    }

    /// Info e excluir ganham destino nas features F7 e F8.
    private func handle(_ action: DeviceAction, for device: DeviceRowModel) {
        if action == .edit { path.append(.editDevice(id: device.id)) }
    }
}
