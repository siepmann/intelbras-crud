import CoreText
import SwiftUI
import UIKit

enum AppFontWeight: CGFloat {
    case regular = 400
    case semibold = 600
}

/// O Style Guide usa só a Open Sans em dois pesos. Um arquivo de fonte variável cobre os dois,
/// escolhidos pelo eixo `wght`; o tamanho acompanha o Dynamic Type.
extension Font {
    static func app(_ size: CGFloat, _ weight: AppFontWeight = .regular) -> Font {
        let weightAxis = 0x7767_6874 // 'wght'
        let variation = UIFontDescriptor.AttributeName(rawValue: kCTFontVariationAttribute as String)
        let descriptor = UIFontDescriptor(fontAttributes: [
            .family: "Open Sans",
            variation: [weightAxis: weight.rawValue]
        ])
        return Font(UIFontMetrics.default.scaledFont(for: UIFont(descriptor: descriptor, size: size)))
    }
}
