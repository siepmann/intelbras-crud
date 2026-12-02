import SwiftUI

/// Paleta do Style Guide (somente tema claro).
enum AppColor {
    static let primary = Color(hex: 0x00B26B)
    static let primarySoft = Color(hex: 0xD6F2E7)
    static let textPrimary = Color(hex: 0x253B40)
    static let textSecondary = Color(hex: 0x9DB3BD)
    static let background = Color(hex: 0xFFFFFF)
    static let surface = Color(hex: 0xFAFAFA)
    static let surfaceStrong = Color(hex: 0xF1F1F1)
    static let borderMedium = Color(hex: 0xDEDFE0)
    static let borderField = Color(hex: 0x8CAAB0)
    static let borderButton = Color(hex: 0xBEC2C4)
    static let error = Color(hex: 0xD72736)
    static let surfaceDark = Color(hex: 0x1A1B1D)
    static let textOnDark = Color(hex: 0xF5EFF7)
}

private extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}
