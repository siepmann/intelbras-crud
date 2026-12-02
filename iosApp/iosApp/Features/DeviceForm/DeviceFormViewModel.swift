import Foundation

@MainActor
final class DeviceFormViewModel: ObservableObject {

    // MARK: - State

    @Published var input = DeviceFormInput() {
        didSet { clearEditedErrors(from: oldValue) }
    }
    @Published var isPasswordVisible = false
    @Published private(set) var issues: [DeviceFormField: DeviceFormIssue] = [:]
    @Published private(set) var submitError: String?
    @Published private(set) var isSaving = false

    // MARK: - Properties

    private let service: DeviceFormService
    private let onSaved: () -> Void
    private let onCancel: () -> Void

    // MARK: - Init

    init(
        service: DeviceFormService,
        onSaved: @escaping () -> Void = {},
        onCancel: @escaping () -> Void = {}
    ) {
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

    /// Valida antes de enviar; erros de campo bloqueiam o envio e só o que a API recusar vira erro geral.
    func submit() async {
        guard !isSaving else { return }
        submitError = nil
        let found = service.validate(input)
        issues = found
        guard found.isEmpty else { return }

        isSaving = true
        defer { isSaving = false }
        do {
            try await service.create(input)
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
}
