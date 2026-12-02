import SwiftUI

/// Tipo de dispositivo na camada de UI, independente do módulo compartilhado.
enum DeviceKind: Equatable {
    case alarm
    case video

    var iconName: String {
        switch self {
        case .alarm: return "bell.badge.fill"
        case .video: return "video.fill"
        }
    }

    var tint: Color {
        switch self {
        case .alarm: return AppTheme.Palette.alarm
        case .video: return AppTheme.Palette.video
        }
    }

    var title: String {
        switch self {
        case .alarm: return "Central de alarme"
        case .video: return "Dispositivo de vídeo"
        }
    }
}
