import Foundation
import SharedLogic

/// Traduz os erros do módulo compartilhado para mensagens em português.
enum UserMessage {
    static func text(for error: Error) -> String {
        switch (error as NSError).userInfo["KotlinException"] {
        case is DeviceError.Network: return Strings.Error.network.string
        case is DeviceError.Timeout: return Strings.Error.timeout.string
        case is DeviceError.Unauthorized: return Strings.Error.unauthorized.string
        case is DeviceError.NotFound: return Strings.Common.notFound.string
        case let conflict as DeviceError.Conflict: return conflictText(for: conflict.field)
        default: return Strings.Error.unknown.string
        }
    }

    private static func conflictText(for field: DeviceField?) -> String {
        switch field {
        case .macAddress: return Strings.Error.conflictMac.string
        case .serial: return Strings.Error.conflictSerial.string
        default: return Strings.Error.conflict.string
        }
    }
}
