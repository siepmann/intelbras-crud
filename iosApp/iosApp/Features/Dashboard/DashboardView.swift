import SwiftUI

struct DashboardView: View {
    @ObservedObject var viewModel: DashboardViewModel

    private var actionsTarget: Binding<DeviceRowModel?> {
        Binding(get: { viewModel.actionsTarget }, set: { if $0 == nil { viewModel.dismissActions() } })
    }

    var body: some View {
        DashboardContent(
            state: viewModel.state,
            syncSummary: viewModel.syncSummary,
            searchText: Binding(get: { viewModel.searchText }, set: viewModel.updateSearchText),
            filter: Binding(get: { viewModel.criteria.filter }, set: viewModel.select(filter:)),
            onMore: viewModel.showActions(for:),
            onRefresh: { await viewModel.refresh() },
            onRetry: { Task { await viewModel.refresh() } },
            onAdd: viewModel.add
        )
        .sheet(item: actionsTarget) { device in
            DeviceActionsSheet(device: device, onSelect: viewModel.perform(_:))
                .presentationDetents([.height(sheetHeight(for: device))])
                .modifier(SheetAppearance())
        }
        .overlay {
            if viewModel.deleteTarget != nil {
                ConfirmationDialog(
                    title: "Remover dispositivo?",
                    message: "Você tem certeza que deseja remover este dispositivo?",
                    isBusy: viewModel.isDeleting,
                    onConfirm: viewModel.confirmDelete,
                    onCancel: viewModel.cancelDelete
                )
            }
        }
        .toolbar(.hidden, for: .navigationBar)
        .task(id: viewModel.criteria) { await viewModel.observe() }
        .task { await viewModel.refresh() }
        .task { await viewModel.observeSyncSummary() }
    }

    private func sheetHeight(for device: DeviceRowModel) -> CGFloat {
        340 + CGFloat(DeviceAction.available(for: device).count - 4) * 56
    }
}

/// Parte sem estado da tela, usada também nos testes de snapshot.
struct DashboardContent: View {
    let state: DashboardViewModel.State
    var syncSummary = SyncSummaryModel.none
    @Binding var searchText: String
    @Binding var filter: DeviceFilterOption
    let onMore: (DeviceRowModel) -> Void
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

            if showsControls {
                SearchBar(text: $searchText)
                    .padding(.top, AppSpacing.lg)
                FilterChips(selection: $filter)
                    .padding(.top, AppSpacing.md)
            }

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
                    DeviceListCard(devices: rows, onOpen: { _ in }, onMore: onMore)
                }
                .padding(.vertical, AppSpacing.lg)
            }
            .scrollDismissesKeyboard(.interactively)
            .refreshable { await onRefresh() }
        case .noResults:
            StatusView(kind: .empty(message: "Nenhum dispositivo encontrado."))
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

    /// Busca e filtros ficam na tela enquanto houver o que buscar, inclusive quando a busca não acha nada.
    private var showsControls: Bool {
        switch state {
        case .content, .noResults: return true
        case .loading, .empty, .error: return false
        }
    }

    /// Um espaço (e não "") mantém a altura da linha e evita salto no layout.
    private var deviceCount: String {
        switch state {
        case .content(let rows, _):
            let count = rows.count == 1 ? "1 dispositivo" : "\(rows.count) dispositivos"
            var parts = [count]
            if syncSummary.pending > 0 {
                parts.append(syncSummary.pending == 1 ? "1 pendente" : "\(syncSummary.pending) pendentes")
            }
            if syncSummary.failed > 0 {
                parts.append(syncSummary.failed == 1 ? "1 com falha" : "\(syncSummary.failed) com falha")
            }
            return parts.joined(separator: " · ")
        case .noResults, .loading, .empty, .error: return " "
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
        ], syncError: nil),
        searchText: .constant(""),
        filter: .constant(.all),
        onMore: { _ in },
        onRefresh: {},
        onRetry: {},
        onAdd: {}
    )
}

private struct SheetAppearance: ViewModifier {
    func body(content: Content) -> some View {
        if #available(iOS 16.4, *) {
            content
                .presentationCornerRadius(24)
                .presentationBackground(AppColor.background)
        } else {
            content
        }
    }
}
