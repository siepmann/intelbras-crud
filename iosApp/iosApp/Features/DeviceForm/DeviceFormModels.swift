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
    case duplicate

    func message(for field: DeviceFormField) -> String {
        switch self {
        case .required: return "Campo obrigatório"
        case .invalidMac: return "MAC inválido. Use 12 caracteres hexadecimais, como AA:BB:CC:DD:EE:FF"
        case .invalidPassword: return "A senha deve ter 4 ou 6 dígitos"
        case .duplicate:
            return field == .macAddress ? "Já existe uma central com esse MAC" : "Já existe uma câmera com esse serial"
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
