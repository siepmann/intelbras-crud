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

    // MARK: - Properties

    private let id: String
    private let service: DeviceDetailsService
    private let copy: (String) -> Void
    private let onFeedback: (FeedbackMessage) -> Void
    private let onBack: () -> Void

    // MARK: - Init

    init(
        id: String,
        service: DeviceDetailsService,
        copy: @escaping (String) -> Void = { UIPasteboard.general.string = $0 },
        onFeedback: @escaping (FeedbackMessage) -> Void = { _ in },
        onBack: @escaping () -> Void = {}
    ) {
        self.id = id
        self.service = service
        self.copy = copy
        self.onFeedback = onFeedback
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
        onFeedback(.success(Strings.Details.copied(row.label).string))
    }

    func back() {
        onBack()
    }
}
