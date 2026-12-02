import Foundation

@MainActor
final class DashboardViewModel: ObservableObject {

    // MARK: - State

    enum State: Equatable {
        case loading
        case content([DeviceRowModel], syncError: String?)
        case empty
        case error(String)
    }

    @Published private var devices: [DeviceRowModel]?
    @Published private var isSyncing = true
    @Published private var syncError: String?

    /// O banco local manda: com dados salvos a lista aparece mesmo se a sincronização falhar.
    var state: State {
        if let devices, !devices.isEmpty { return .content(devices, syncError: syncError) }
        if isSyncing { return .loading }
        if let syncError { return .error(syncError) }
        return devices == nil ? .loading : .empty
    }

    // MARK: - Properties

    private let listing: DeviceListing

    // MARK: - Init

    init(listing: DeviceListing) {
        self.listing = listing
    }

    // MARK: - Actions

    /// Observa o banco e sincroniza com a API; só termina quando a observação é cancelada.
    func start() async {
        await withTaskGroup(of: Void.self) { group in
            group.addTask { await self.observe() }
            group.addTask { await self.refresh() }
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

    private func observe() async {
        for await devices in listing.observeDevices() {
            self.devices = devices
        }
    }
}
