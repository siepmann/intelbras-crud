import Foundation

@MainActor
final class DashboardViewModel: ObservableObject {

    // MARK: - State

    enum State: Equatable {
        case loading
        case content([DeviceRowModel], syncError: String?)
        case noResults
        case empty
        case error(String)
    }

    /// Busca (já com *debounce*) e filtro que definem o que o banco local devolve.
    struct Criteria: Equatable {
        var query = ""
        var filter: DeviceFilterOption = .all

        var isActive: Bool { !query.isEmpty || filter != .all }
    }

    @Published private(set) var searchText = ""
    @Published private(set) var criteria = Criteria()
    @Published private(set) var actionsTarget: DeviceRowModel?
    @Published private(set) var deleteTarget: DeviceRowModel?
    @Published private(set) var isDeleting = false
    @Published private(set) var syncSummary = SyncSummaryModel.none
    @Published private(set) var totalCount = 0
    @Published private var devices: [DeviceRowModel]?
    @Published private var isSyncing = true
    @Published private var syncError: String?
    private var isRefreshing = false
    private var hasAppeared = false
    private var hasPendingReconnection = false

    /// O banco local manda: com dados salvos a lista aparece mesmo se a sincronização falhar.
    var state: State {
        if let devices, !devices.isEmpty { return .content(devices, syncError: syncError) }
        if devices != nil, criteria.isActive { return .noResults }
        if isSyncing { return .loading }
        if let syncError { return .error(syncError) }
        return devices == nil ? .loading : .empty
    }

    // MARK: - Properties

    private(set) var debounceTask: Task<Void, Never>?
    private(set) var favoriteTask: Task<Void, Never>?
    private(set) var deleteTask: Task<Void, Never>?
    private(set) var syncTask: Task<Void, Never>?
    private let listing: DeviceListing
    private let debounce: Duration
    private let sleep: (Duration) async throws -> Void
    private let onFeedback: (FeedbackMessage) -> Void
    private let onAction: (DeviceAction, DeviceRowModel) -> Void
    private let onAdd: () -> Void

    // MARK: - Init

    init(
        listing: DeviceListing,
        debounce: Duration = .milliseconds(300),
        sleep: @escaping (Duration) async throws -> Void = { try await Task.sleep(for: $0) },
        onFeedback: @escaping (FeedbackMessage) -> Void = { _ in },
        onAction: @escaping (DeviceAction, DeviceRowModel) -> Void = { _, _ in },
        onAdd: @escaping () -> Void = {}
    ) {
        self.onAdd = onAdd
        self.onFeedback = onFeedback
        self.onAction = onAction
        self.listing = listing
        self.debounce = debounce
        self.sleep = sleep
    }

    // MARK: - Actions

    /// Observa o banco para os critérios atuais; a view reinicia a observação quando eles mudam.
    func observe() async {
        for await devices in listing.observeDevices(query: criteria.query, filter: criteria.filter) {
            self.devices = devices
        }
    }

    /// O contador do cabeçalho é sempre o total salvo, mesmo com busca ou filtro ativos.
    func observeTotalCount() async {
        for await count in listing.observeTotalCount() {
            totalCount = count
        }
    }

    func observeSyncSummary() async {
        for await summary in listing.observeSyncSummary() {
            syncSummary = summary
        }
    }

    /// A primeira exibição carrega normalmente; cada retorno à tela atualiza em silêncio.
    func onAppear() async {
        let isReturn = hasAppeared
        hasAppeared = true
        await refresh(isSilent: isReturn)
    }

    /// A cada retorno da conexão atualiza em silêncio; se já houver um refresh em andamento, repete ao final dele.
    func observeReconnections() async {
        for await _ in listing.observeReconnections() {
            if isRefreshing {
                hasPendingReconnection = true
            } else {
                await refresh(isSilent: true)
            }
        }
    }

    func refresh(isSilent: Bool = false) async {
        guard !isRefreshing else { return }
        isRefreshing = true
        defer { isRefreshing = false }
        var silent = isSilent
        repeat {
            hasPendingReconnection = false
            await sync(isSilent: silent)
            silent = true
        } while hasPendingReconnection && !Task.isCancelled
    }

    /// Em silêncio não há tela de carregamento e a mensagem anterior fica até sair o resultado.
    private func sync(isSilent: Bool) async {
        if !isSilent {
            isSyncing = true
            syncError = nil
        }
        defer { isSyncing = false }
        do {
            try await listing.refresh()
            syncError = nil
        } catch {
            if !Task.isCancelled { syncError = UserMessage.text(for: error) }
        }
    }

    /// O texto digitado aparece na hora; a consulta só muda depois da pausa na digitação.
    func updateSearchText(_ text: String) {
        searchText = text
        debounceTask?.cancel()
        debounceTask = Task { [weak self, debounce, sleep] in
            do { try await sleep(debounce) } catch { return }
            guard !Task.isCancelled else { return }
            self?.criteria.query = text.trimmingCharacters(in: .whitespacesAndNewlines)
        }
    }

    func select(filter: DeviceFilterOption) {
        criteria.filter = filter
    }

    /// Grava só no banco local; a lista se atualiza pela observação.
    /// Favoritar leva à aba Favoritos; desfavoritar volta para Todos.
    func toggleFavorite(_ device: DeviceRowModel) {
        let (id, isFavorite) = (device.id, !device.isFavorite)
        favoriteTask = Task { [weak self, listing, onFeedback] in
            do {
                try await listing.setFavorite(id: id, isFavorite: isFavorite)
                self?.select(filter: isFavorite ? .favorites : .all)
            } catch {
                onFeedback(.error(from: error))
            }
        }
    }

    func add() {
        onAdd()
    }

    func showActions(for device: DeviceRowModel) {
        actionsTarget = device
    }

    func dismissActions() {
        actionsTarget = nil
    }

    /// Fecha o menu e entrega a ação ao dono da navegação.
    func perform(_ action: DeviceAction) {
        guard let device = actionsTarget else { return }
        actionsTarget = nil
        switch action {
        case .toggleFavorite: toggleFavorite(device)
        case .delete: deleteTarget = device
        case .retrySync: syncTask = Task { [listing] in await listing.retrySync(id: device.id) }
        case .discardChanges: syncTask = Task { [listing] in await listing.discardChanges(id: device.id) }
        case .info, .edit: onAction(action, device)
        }
    }

    func cancelDelete() {
        guard !isDeleting else { return }
        deleteTarget = nil
    }

    /// Remove no servidor e no banco; a lista se atualiza pela observação. Em erro, o dispositivo permanece.
    func confirmDelete() {
        guard let device = deleteTarget, !isDeleting else { return }
        isDeleting = true
        deleteTask = Task { [listing, onFeedback] in
            do {
                let result = try await listing.delete(id: device.id, kind: device.kind)
                onFeedback(result.feedback(done: Strings.Form.deleted, offline: Strings.Sync.removedOffline))
            } catch {
                onFeedback(.error(from: error))
            }
            deleteTarget = nil
            isDeleting = false
        }
    }
}
