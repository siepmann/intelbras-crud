import SwiftUI

/// Estilos tipográficos do Style Guide (Open Sans Regular 400 e SemiBold 600).
/// Sem o arquivo da fonte no bundle, o SwiftUI usa a fonte do sistema.
enum AppFont {
    static let title = Font.custom("OpenSans-SemiBold", size: 17, relativeTo: .headline)
    static let body = Font.custom("OpenSans-Regular", size: 15, relativeTo: .body)
    static let subtitle = Font.custom("OpenSans-Regular", size: 15, relativeTo: .subheadline)
    static let caption = Font.custom("OpenSans-Regular", size: 12, relativeTo: .caption)
    static let chip = Font.custom("OpenSans-SemiBold", size: 15, relativeTo: .subheadline)
    static let icon = Font.custom("OpenSans-Regular", size: 20, relativeTo: .title3)
}
