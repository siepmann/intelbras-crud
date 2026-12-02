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
        VStack(spacing: AppSpacing.lg) {
            switch kind {
            case .loading:
                ProgressView()
                    .controlSize(.large)
                Text("Carregando…")
                    .foregroundStyle(AppColor.textSecondary)
            case .empty(let message):
                icon("tray")
                Text(message)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(AppColor.textSecondary)
            case .error(let message):
                icon("exclamationmark.triangle")
                Text(message)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(AppColor.textPrimary)
                if let onRetry {
                    Button("Tentar novamente", action: onRetry)
                        .buttonStyle(.borderedProminent)
                        .tint(AppColor.primary)
                }
            }
        }
        .padding(AppSpacing.xl)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .contain)
    }

    private func icon(_ name: String) -> some View {
        Image(systemName: name)
            .font(.system(size: AppSize.statusIcon))
            .foregroundStyle(AppColor.textSecondary)
            .accessibilityHidden(true)
    }
}

#Preview("Loading") { StatusView(kind: .loading) }
#Preview("Empty") { StatusView(kind: .empty(message: "Nenhum dispositivo encontrado")) }
#Preview("Error") { StatusView(kind: .error(message: "Sem conexão com o servidor"), onRetry: {}) }
