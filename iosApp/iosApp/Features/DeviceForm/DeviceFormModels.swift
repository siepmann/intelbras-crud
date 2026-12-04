import Foundation

enum DeviceFormField: Hashable {
    case name
    case macAddress
    case serial
    case username
    case password
}

enum DeviceFormIssue: Equatable {
    case required
    case invalidMac
    case invalidPassword
    case invalidSerial
    case duplicate

    func message(for field: DeviceFormField) -> String {
        switch self {
        case .required: return Strings.Form.required.string
        case .invalidMac: return Strings.Form.invalidMac.string
        case .invalidPassword: return Strings.Form.invalidPassword.string
        case .invalidSerial: return Strings.Form.invalidSerial.string
        case .duplicate:
            return (field == .macAddress ? Strings.Form.duplicateMac : Strings.Form.duplicateSerial).string
        }
    }
}

/// Texto digitado no formulário; a normalização e a validação ficam no módulo compartilhado.
struct DeviceFormInput: Equatable {
    var kind: DeviceKind = .alarm
    var name = ""
    var macAddress = ""
    var serial = ""
    var username = ""
    var password = ""
}

enum DeviceFormMode: Equatable {
    case create
    case edit(id: String)
}

enum DeviceFormError: Error, Equatable {
    case conflict(DeviceFormField)
    case failure(String)
}
