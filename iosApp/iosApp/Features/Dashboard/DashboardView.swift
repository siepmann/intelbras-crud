import SwiftUI

struct DashboardView: View {
    @ObservedObject var viewModel: DashboardViewModel

    var body: some View {
        DashboardContent(
            state: viewModel.state,
            onRefresh: { await viewModel.refresh() },
            onRetry: { Task { await viewModel.refresh() } },
            onAdd: {}
        )
        .toolbar(.hidden, for: .navigationBar)
        .task { await viewModel.start() }
    }
}

/// Parte sem estado da tela, usada também nos testes de snapshot.
struct DashboardContent: View {
    let state: DashboardViewModel.State
    let onRefresh: () async -> Void
    let onRetry: () -> Void
    let onAdd: () -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Text("Meus dispositivos")
                .font(.app(24, .semibold))
                .accessibilityAddTraits(.isHeader)
                .padding(.top, AppSpacing.xl)
            Text(deviceCount)
                .font(.app(14))

            content
                .frame(maxWidth: .infinity, maxHeight: .infinity)

            addButton
        }
        .foregroundStyle(AppColor.textPrimary)
        .padding(.horizontal, AppSpacing.lg)
        .background(AppColor.background.ignoresSafeArea())
    }

    @ViewBuilder
    private var content: some View {
        switch state {
        case .loading:
            StatusView(kind: .loading)
        case .content(let rows, let syncError):
            ScrollView {
                VStack(alignment: .leading, spacing: AppSpacing.md) {
                    if let syncError {
                        Text("\(syncError) Mostrando os últimos dados salvos.")
                            .font(.app(14))
                            .foregroundStyle(AppColor.error)
                    }
                    DeviceListCard(devices: rows, onOpen: { _ in }, onMore: { _ in })
                }
                .padding(.vertical, AppSpacing.lg)
            }
            .refreshable { await onRefresh() }
        case .empty:
            scrollable(StatusView(kind: .empty(message: "Nenhum dispositivo cadastrado."), onRetry: onRetry))
        case .error(let message):
            scrollable(StatusView(kind: .error(message: message), onRetry: onRetry))
        }
    }

    private var addButton: some View {
        Button(action: onAdd) {
            HStack(spacing: AppSpacing.md) {
                Image("ic_add")
                Text("Adicionar")
                    .font(.app(16))
            }
            .foregroundStyle(AppColor.textPrimary)
            .frame(maxWidth: .infinity, minHeight: AppSize.field)
            .background(AppColor.surfaceStrong, in: Capsule())
        }
        .padding(.vertical, AppSpacing.lg)
    }

    private var deviceCount: String {
        guard case .content(let rows, _) = state else { return "Nenhum dispositivo" }
        return rows.count == 1 ? "1 dispositivo" : "\(rows.count) dispositivos"
    }

    /// O `refreshable` só funciona dentro de uma rolagem, então os estados sem lista também rolam.
    private func scrollable(_ content: some View) -> some View {
        GeometryReader { proxy in
            ScrollView {
                content.frame(minHeight: proxy.size.height)
            }
            .refreshable { await onRefresh() }
        }
    }
}

#Preview("Content") {
    DashboardContent(
        state: .content([
            DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: true),
            DeviceRowModel(id: "2", name: "Câmera Garagem", subtitle: "SN-998", kind: .video, isFavorite: false)
        ], syncError: nil),
        onRefresh: {},
        onRetry: {},
        onAdd: {}
    )
}
