import Foundation

@MainActor
final class DeviceFormViewModel: ObservableObject {

    // MARK: - State

    @Published var input = DeviceFormInput() {
        didSet {
            clearFieldsIfKindChanged(from: oldValue)
            limitPassword()
            clearEditedErrors(from: oldValue)
        }
    }
    @Published var isPasswordVisible = false
    @Published private(set) var issues: [DeviceFormField: DeviceFormIssue] = [:]
    @Published private(set) var submitError: String?
    @Published private(set) var isSaving = false
    @Published private(set) var isLoading = false

    static let alarmPasswordMaxLength = 6
    static let videoPasswordMaxLength = 16

    let mode: DeviceFormMode

    // MARK: - Properties

    private let service: DeviceFormService
    private let onFeedback: (FeedbackMessage) -> Void
    private let onSaved: () -> Void
    private let onCancel: () -> Void
    private var original: DeviceFormInput?

    var title: String { (mode == .create ? Strings.Form.newDevice : Strings.Form.editDevice).string }
    var isEditing: Bool { mode != .create }

    // MARK: - Init

    init(
        service: DeviceFormService,
        mode: DeviceFormMode = .create,
        onFeedback: @escaping (FeedbackMessage) -> Void = { _ in },
        onSaved: @escaping () -> Void = {},
        onCancel: @escaping () -> Void = {}
    ) {
        self.mode = mode
        self.onFeedback = onFeedback
        self.onCancel = onCancel
        self.service = service
        self.onSaved = onSaved
    }

    // MARK: - Actions

    func errorMessage(for field: DeviceFormField) -> String? {
        issues[field]?.message(for: field)
    }

    func cancel() {
        onCancel()
    }

    /// No modo de edição, preenche o formulário com o dispositivo atual.
    func load() async {
        guard case .edit(let id) = mode, original == nil else { return }
        isLoading = true
        defer { isLoading = false }
        do {
            let loaded = try await service.load(id: id)
            original = loaded
            input = loaded
        } catch DeviceFormError.failure(let message) {
            submitError = message
        } catch {
            submitError = error.localizedDescription
        }
    }

    /// Valida antes de enviar; erros de campo bloqueiam o envio e só o que a API recusar vira erro geral.
    func submit() async {
        guard !isSaving, !isLoading else { return }
        if isEditing, original == nil { return }
        submitError = nil
        let found = service.validate(input)
        issues = found
        guard found.isEmpty else { return }

        if input == original {
            onSaved()
            return
        }

        isSaving = true
        defer { isSaving = false }
        do {
            let result: WriteResult
            switch mode {
            case .create: result = try await service.create(input)
            case .edit(let id): result = try await service.update(id: id, input: input)
            }
            onFeedback(result.feedback(
                done: isEditing ? Strings.Form.updated : Strings.Form.created,
                offline: Strings.Sync.savedOffline
            ))
            onSaved()
        } catch DeviceFormError.conflict(let field) {
            issues = [field: .duplicate]
        } catch DeviceFormError.failure(let message) {
            submitError = message
        } catch {
            submitError = error.localizedDescription
        }
    }

    // MARK: - Private

    /// Alarme: só dígitos, até 6. Vídeo: qualquer caractere, até 16. Digitar além do limite é ignorado.
    private func limitPassword() {
        let limited: String
        switch input.kind {
        case .alarm: limited = String(input.password.filter(\.isASCIINumber).prefix(Self.alarmPasswordMaxLength))
        case .video: limited = String(input.password.prefix(Self.videoPasswordMaxLength))
        }
        if limited != input.password { input.password = limited }
    }

    /// Corrigir um campo remove só o erro dele; trocar o tipo descarta erros dos campos que somem.
    private func clearEditedErrors(from old: DeviceFormInput) {
        guard !issues.isEmpty || submitError != nil else { return }
        if old.kind != input.kind {
            issues = [:]
            submitError = nil
            return
        }
        if old.name != input.name { issues[.name] = nil }
        if old.macAddress != input.macAddress { issues[.macAddress] = nil }
        if old.serial != input.serial { issues[.serial] = nil }
        if old.username != input.username { issues[.username] = nil }
        if old.password != input.password { issues[.password] = nil }
    }

    private func clearFieldsIfKindChanged(from old: DeviceFormInput) {
        guard !isEditing, old.kind != input.kind else { return }
        input = DeviceFormInput(kind: input.kind)
    }
}

private extension Character {
    var isASCIINumber: Bool { isASCII && isNumber }
}
