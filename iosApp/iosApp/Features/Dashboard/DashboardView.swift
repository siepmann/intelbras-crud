import SwiftUI

struct DashboardView: View {
    @ObservedObject var viewModel: DashboardViewModel

    var body: some View {
        DashboardContent(
            state: viewModel.state,
            onRefresh: { await viewModel.refresh() },
            onRetry: { Task { await viewModel.refresh() } }
        )
        .navigationTitle("Dispositivos")
        .task { await viewModel.start() }
    }
}

/// Parte sem estado da tela, usada também nos testes de snapshot.
struct DashboardContent: View {
    let state: DashboardViewModel.State
    let onRefresh: () async -> Void
    let onRetry: () -> Void

    var body: some View {
        ZStack {
            AppColor.background.ignoresSafeArea()
            switch state {
            case .loading:
                StatusView(kind: .loading)
            case .content(let rows):
                List(rows) { row in
                    DeviceRow(model: row, onToggleFavorite: {})
                        .listRowBackground(AppColor.background)
                }
                .listStyle(.plain)
                .refreshable { await onRefresh() }
            case .empty:
                scrollable(StatusView(kind: .empty(message: "Nenhum dispositivo cadastrado")))
            case .error(let message):
                scrollable(StatusView(kind: .error(message: message), onRetry: onRetry))
            }
        }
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
        ]),
        onRefresh: {},
        onRetry: {}
    )
}
