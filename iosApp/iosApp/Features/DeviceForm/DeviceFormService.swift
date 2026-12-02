import Foundation
import SharedLogic

/// Contrato entre o formulário e o módulo compartilhado; permite trocar o repositório por um spy nos testes.
protocol DeviceFormService {
    func validate(_ input: DeviceFormInput) -> [DeviceFormField: DeviceFormIssue]
    func create(_ input: DeviceFormInput) async throws
}

struct SharedDeviceFormService: DeviceFormService {
    private let repository: DeviceRepository

    init(repository: DeviceRepository = SharedLogicIosKt.sharedDeviceRepository()) {
        self.repository = repository
    }

    func validate(_ input: DeviceFormInput) -> [DeviceFormField: DeviceFormIssue] {
        Self.validate(input)
    }

    static func validate(_ input: DeviceFormInput) -> [DeviceFormField: DeviceFormIssue] {
        switch onEnum(of: DeviceValidator.shared.validate(draft: makeDraft(from: input))) {
        case .valid:
            return [:]
        case .invalid(let invalid):
            return Dictionary(
                invalid.errors.map { ($0.field.form, $0.issue.form) },
                uniquingKeysWith: { first, _ in first }
            )
        }
    }

    func create(_ input: DeviceFormInput) async throws {
        do {
            try await repository.create(draft: Self.makeDraft(from: input))
        } catch {
            throw Self.translate(error)
        }
    }

    private static func makeDraft(from input: DeviceFormInput) -> DeviceDraft {
        switch input.kind {
        case .alarm:
            return DeviceDraftAlarm(name: input.name, macAddress: input.macAddress, password: input.password)
        case .video:
            return DeviceDraftVideo(
                name: input.name, serial: input.serial, username: input.username, password: input.password
            )
        }
    }

    private static func translate(_ error: Error) -> DeviceFormError {
        if let conflict = error.asKotlin as? DeviceError.Conflict, let field = conflict.field {
            return .conflict(field.form)
        }
        return .failure(error.localizedDescription)
    }
}

private extension Error {
    var asKotlin: Any? {
        (self as NSError).userInfo["KotlinException"]
    }
}

private extension DeviceField {
    var form: DeviceFormField {
        switch self {
        case .name: return .name
        case .macAddress: return .macAddress
        case .serial: return .serial
        case .username: return .username
        case .password: return .password
        }
    }
}

private extension FieldIssue {
    var form: DeviceFormIssue {
        switch self {
        case .required: return .required
        case .invalidMac: return .invalidMac
        case .invalidPassword: return .invalidPassword
        }
    }
}
