import SwiftUI

/// Rotas empilhadas sobre o dashboard; ganham casos a cada feature (detalhes, edição).
enum AppRoute: Hashable {
    case addDevice
    case editDevice(id: String)
    case details(id: String)
}

/// Dono da navegação e da criação dos ViewModels.
@MainActor
final class AppCoordinator: ObservableObject {
    @Published var path: [AppRoute] = []
    let feedback = FeedbackCenter()

    private(set) lazy var dashboardViewModel = DashboardViewModel(
        listing: listing,
        onFeedback: { [weak self] in self?.feedback.show($0) },
        onAction: { [weak self] action, device in self?.handle(action, for: device) },
        onAdd: { [weak self] in self?.path.append(.addDevice) }
    )

    private let listing: DeviceListing
    private let formService: () -> DeviceFormService
    private let detailsService: () -> DeviceDetailsService

    init(
        listing: DeviceListing = SharedDeviceListing(),
        formService: @escaping () -> DeviceFormService = { SharedDeviceFormService() },
        detailsService: @escaping () -> DeviceDetailsService = { SharedDeviceDetailsService() }
    ) {
        self.listing = listing
        self.formService = formService
        self.detailsService = detailsService
    }

    func makeDeviceFormViewModel(mode: DeviceFormMode = .create) -> DeviceFormViewModel {
        DeviceFormViewModel(
            service: formService(),
            mode: mode,
            onFeedback: { [weak self] in self?.feedback.show($0) },
            onSaved: { [weak self] in self?.path.removeLast() },
            onCancel: { [weak self] in self?.path.removeLast() }
        )
    }

    func makeDeviceDetailsViewModel(id: String) -> DeviceDetailsViewModel {
        DeviceDetailsViewModel(
            id: id,
            service: detailsService(),
            onFeedback: { [weak self] in self?.feedback.show($0) },
            onBack: { [weak self] in self?.path.removeLast() }
        )
    }

    /// Excluir é tratado pelo próprio dashboard (confirmação); aqui ficam as ações que navegam.
    private func handle(_ action: DeviceAction, for device: DeviceRowModel) {
        switch action {
        case .edit: path.append(.editDevice(id: device.id))
        case .info: path.append(.details(id: device.id))
        case .toggleFavorite, .delete, .retrySync, .discardChanges: break
        }
    }
}
