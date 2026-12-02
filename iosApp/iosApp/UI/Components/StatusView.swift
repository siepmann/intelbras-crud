import SwiftUI

/// Estados sem conteúdo da lista: carregando, vazio e erro com "tentar de novo".
struct StatusView: View {
    enum Kind: Equatable {
        case loading
        case empty(message: String)
        case error(message: String)
    }

    let kind: Kind
    var onRetry: (() -> Void)?

    var body: some View {
        VStack(spacing: AppSpacing.sm) {
            switch kind {
            case .loading:
                ProgressView()
                    .tint(AppColor.primary)
            case .empty(let message), .error(let message):
                Text(message)
                    .font(.app(16))
                    .foregroundStyle(AppColor.textPrimary)
                    .multilineTextAlignment(.center)
                if let onRetry {
                    Button(action: onRetry) { Text(Strings.Common.retry) }
                        .font(.app(14, .semibold))
                        .foregroundStyle(AppColor.primary)
                        .frame(minHeight: AppSize.minTouchTarget)
                }
            }
        }
        .padding(32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .contain)
    }
}

#Preview("Loading") { StatusView(kind: .loading) }
#Preview("Empty") { StatusView(kind: .empty(message: "Nenhum dispositivo cadastrado."), onRetry: {}) }
#Preview("Error") { StatusView(kind: .error(message: "Sem conexão com o servidor"), onRetry: {}) }
