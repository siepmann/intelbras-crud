/// Tipo de dispositivo na camada de UI, independente do módulo compartilhado.
enum DeviceKind: Equatable {
    case alarm
    case video

    /// Ícones do Style Guide: `icon/device-type-1` (alarme) e `icon/device-type-2` (câmera).
    var iconName: String {
        switch self {
        case .alarm: return "ic_alarm"
        case .video: return "ic_camera"
        }
    }

    var title: String {
        switch self {
        case .alarm: return "Alarme"
        case .video: return "Câmera"
        }
    }
}
