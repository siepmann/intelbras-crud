import SwiftUI

/// Tokens visuais do app. As cores semânticas do sistema garantem tema claro e escuro.
enum AppTheme {
    enum Spacing {
        static let xs: CGFloat = 4
        static let sm: CGFloat = 8
        static let md: CGFloat = 12
        static let lg: CGFloat = 16
        static let xl: CGFloat = 24
    }

    enum Radius {
        static let card: CGFloat = 14
        static let chip: CGFloat = 20
        static let field: CGFloat = 12
    }

    enum Palette {
        static let brand = Color(red: 0.0, green: 0.55, blue: 0.25)
        static let favorite = Color.yellow
        static let alarm = Color.orange
        static let video = Color.blue
        static let danger = Color.red
        static let background = Color(.systemGroupedBackground)
        static let surface = Color(.secondarySystemGroupedBackground)
        static let fieldBackground = Color(.tertiarySystemFill)
    }

    enum Typography {
        static let title = Font.headline
        static let subtitle = Font.subheadline
        static let caption = Font.caption
    }
}
