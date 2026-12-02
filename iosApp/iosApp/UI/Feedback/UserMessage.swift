import Foundation
import SharedLogic

/// Traduz os erros do módulo compartilhado para mensagens em português.
enum UserMessage {
    static func text(for error: Error) -> String {
        switch (error as NSError).userInfo["KotlinException"] {
        case is DeviceError.Network: return "Sem conexão com a internet."
        case is DeviceError.Timeout: return "O servidor demorou para responder."
        case is DeviceError.Unauthorized: return "Token de acesso inválido."
        case is DeviceError.NotFound: return "Dispositivo não encontrado."
        case let conflict as DeviceError.Conflict: return conflictText(for: conflict.field)
        default: return "Ocorreu um erro inesperado."
        }
    }

    private static func conflictText(for field: DeviceField?) -> String {
        switch field {
        case .macAddress: return "Já existe um dispositivo com esse MAC Address."
        case .serial: return "Já existe um dispositivo com esse número de série."
        default: return "Já existe um dispositivo com esse identificador."
        }
    }
}
