import Foundation

/// Mensagem curta mostrada ao usuário depois de uma operação (sucesso ou erro).
struct FeedbackMessage: Equatable, Identifiable {
    enum Style: Equatable {
        case success
        case error
    }

    let id = UUID()
    let text: String
    let style: Style

    static func success(_ text: String) -> FeedbackMessage {
        FeedbackMessage(text: text, style: .success)
    }

    static func error(_ text: String) -> FeedbackMessage {
        FeedbackMessage(text: text, style: .error)
    }

    static func error(from error: Error) -> FeedbackMessage {
        .error(UserMessage.text(for: error))
    }
}

/// Se a escrita já chegou ao servidor ou ficou na fila offline.
enum WriteResult: Equatable {
    case synced
    case queued

    /// Escritas na fila não foram "concluídas" de fato; o aviso diz que serão enviadas depois.
    func feedback(done: LocalizedStringResource, offline: LocalizedStringResource) -> FeedbackMessage {
        switch self {
        case .synced: return .success(done.string)
        case .queued: return .success("\(offline.string) \(Strings.Sync.willBeSent.string)")
        }
    }
}

/// Fila de uma mensagem só: cada uma é exibida uma vez e a mais nova substitui a anterior.
@MainActor
final class FeedbackCenter: ObservableObject {
    @Published private(set) var current: FeedbackMessage?

    func show(_ message: FeedbackMessage) {
        current = message
    }

    /// Só remove a mensagem indicada; um aviso mais novo não é apagado pelo temporizador do anterior.
    func dismiss(_ message: FeedbackMessage) {
        guard current?.id == message.id else { return }
        current = nil
    }
}
