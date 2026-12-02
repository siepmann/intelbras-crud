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
    @Published private var devices: [DeviceRowModel]?
    @Published private var isSyncing = true
    @Published private var syncError: String?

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
    private let listing: DeviceListing
    private let debounce: Duration
    private let sleep: (Duration) async throws -> Void

    // MARK: - Init

    init(
        listing: DeviceListing,
        debounce: Duration = .milliseconds(300),
        sleep: @escaping (Duration) async throws -> Void = { try await Task.sleep(for: $0) }
    ) {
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

    func refresh() async {
        isSyncing = true
        syncError = nil
        do {
            try await listing.refresh()
        } catch {
            if !Task.isCancelled { syncError = error.localizedDescription }
        }
        isSyncing = false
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
}
