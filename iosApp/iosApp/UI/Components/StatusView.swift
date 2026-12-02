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
        VStack(spacing: AppTheme.Spacing.lg) {
            switch kind {
            case .loading:
                ProgressView()
                    .controlSize(.large)
                Text("Carregando…")
                    .foregroundStyle(.secondary)
            case .empty(let message):
                icon("tray")
                Text(message)
                    .multilineTextAlignment(.center)
                    .foregroundStyle(.secondary)
            case .error(let message):
                icon("exclamationmark.triangle")
                Text(message)
                    .multilineTextAlignment(.center)
                if let onRetry {
                    Button("Tentar novamente", action: onRetry)
                        .buttonStyle(.borderedProminent)
                        .tint(AppTheme.Palette.brand)
                }
            }
        }
        .padding(AppTheme.Spacing.xl)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .accessibilityElement(children: .contain)
    }

    private func icon(_ name: String) -> some View {
        Image(systemName: name)
            .font(.system(size: 44))
            .foregroundStyle(.secondary)
            .accessibilityHidden(true)
    }
}

#Preview("Loading") { StatusView(kind: .loading) }
#Preview("Empty") { StatusView(kind: .empty(message: "Nenhum dispositivo encontrado")) }
#Preview("Error") { StatusView(kind: .error(message: "Sem conexão com o servidor"), onRetry: {}) }
