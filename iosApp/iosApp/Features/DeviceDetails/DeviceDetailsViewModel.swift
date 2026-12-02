import Foundation
import UIKit

@MainActor
final class DeviceDetailsViewModel: ObservableObject {

    // MARK: - State

    enum State: Equatable {
        case loading
        case content(DeviceDetailsModel)
        case notFound
    }

    @Published private(set) var state = State.loading
    @Published private(set) var feedback: String?

    // MARK: - Properties

    private let id: String
    private let service: DeviceDetailsService
    private let copy: (String) -> Void
    private let onBack: () -> Void

    // MARK: - Init

    init(
        id: String,
        service: DeviceDetailsService,
        copy: @escaping (String) -> Void = { UIPasteboard.general.string = $0 },
        onBack: @escaping () -> Void = {}
    ) {
        self.id = id
        self.service = service
        self.copy = copy
        self.onBack = onBack
    }

    // MARK: - Actions

    /// Acompanha o banco local: uma edição ou remoção reflete na tela aberta.
    func observe() async {
        for await model in service.observeDevice(id: id) {
            state = model.map(State.content) ?? .notFound
        }
    }

    func copyValue(of row: DeviceDetailRow) {
        copy(row.value)
        feedback = "\(row.label) copiado"
    }

    func dismissFeedback() {
        feedback = nil
    }

    func back() {
        onBack()
    }
}
