import SharedLogic

/// Contrato entre o ViewModel e o módulo compartilhado; permite trocar o repositório por um spy nos testes.
protocol DeviceListing {
    func observeDevices(query: String, filter: DeviceFilterOption) -> AsyncStream<[DeviceRowModel]>
    func refresh() async throws
    func setFavorite(id: String, isFavorite: Bool) async throws
    func delete(id: String, kind: DeviceKind) async throws -> WriteResult
    func observeTotalCount() -> AsyncStream<Int>
    func observeSyncSummary() -> AsyncStream<SyncSummaryModel>
    func retrySync(id: String) async
    func discardChanges(id: String) async
    func observeReconnections() -> AsyncStream<Void>
}

/// Quantas escritas offline aguardam envio e quantas desistiram de ser enviadas sozinhas.
struct SyncSummaryModel: Equatable {
    var pending = 0
    var failed = 0

    static let none = SyncSummaryModel()
}

/// Adapta o `DeviceRepository` (Kotlin, via SKIE) para os modelos da UI.
struct SharedDeviceListing: DeviceListing {
    private let repository: DeviceRepository
    private let offlineSync: OfflineSync

    init(
        repository: DeviceRepository = SharedLogicIosKt.sharedDeviceRepository(),
        offlineSync: OfflineSync = SharedLogicIosKt.sharedOfflineSync()
    ) {
        self.repository = repository
        self.offlineSync = offlineSync
    }

    func observeDevices(query: String, filter: DeviceFilterOption) -> AsyncStream<[DeviceRowModel]> {
        let repository = repository
        return AsyncStream { continuation in
            let task = Task {
                for await devices in repository.observeDevices(query: query, filter: filter.shared) {
                    continuation.yield(devices.map(Self.makeRow))
                }
                continuation.finish()
            }
            continuation.onTermination = { _ in task.cancel() }
        }
    }

    func refresh() async throws {
        try await repository.refresh()
    }

    func setFavorite(id: String, isFavorite: Bool) async throws {
        try await repository.setFavorite(id: id, favorite: isFavorite)
    }

    func delete(id: String, kind: DeviceKind) async throws -> WriteResult {
        try await repository.delete(id: id, type: kind == .alarm ? .alarm : .video).result
    }

    /// Total de dispositivos salvos, sem busca nem filtro.
    func observeTotalCount() -> AsyncStream<Int> {
        let repository = repository
        return AsyncStream { continuation in
            let task = Task {
                for await devices in repository.observeDevices(query: "", filter: .all) {
                    continuation.yield(devices.count)
                }
                continuation.finish()
            }
            continuation.onTermination = { _ in task.cancel() }
        }
    }

    func observeSyncSummary() -> AsyncStream<SyncSummaryModel> {
        let offlineSync = offlineSync
        return AsyncStream { continuation in
            let task = Task {
                for await summary in offlineSync.observeSummary() {
                    continuation.yield(SyncSummaryModel(pending: Int(summary.pending), failed: Int(summary.failed)))
                }
                continuation.finish()
            }
            continuation.onTermination = { _ in task.cancel() }
        }
    }

    func retrySync(id: String) async {
        try? await offlineSync.retry(deviceId: id)
    }

    func discardChanges(id: String) async {
        try? await offlineSync.discard(deviceId: id)
    }

    func observeReconnections() -> AsyncStream<Void> {
        let offlineSync = offlineSync
        return AsyncStream { continuation in
            let task = Task {
                for await _ in offlineSync.observeReconnections() {
                    continuation.yield()
                }
                continuation.finish()
            }
            continuation.onTermination = { _ in task.cancel() }
        }
    }

    private static func makeRow(from device: Device) -> DeviceRowModel {
        switch onEnum(of: device) {
        case .alarm(let alarm):
            return DeviceRowModel(
                id: alarm.id,
                name: alarm.name,
                subtitle: DeviceValidator.shared.formatMac(mac: alarm.macAddress),
                kind: .alarm,
                isFavorite: alarm.isFavorite,
                syncState: alarm.syncState.model
            )
        case .video(let video):
            return DeviceRowModel(
                id: video.id, name: video.name, subtitle: video.serial, kind: .video, isFavorite: video.isFavorite,
                syncState: video.syncState.model
            )
        }
    }
}

private extension SyncState {
    var model: DeviceSyncState {
        switch self {
        case .synced: return .synced
        case .pending: return .pending
        case .failed: return .failed
        }
    }
}

private extension DeviceFilterOption {
    var shared: DeviceFilter {
        switch self {
        case .all: return .all
        case .favorites: return .favorites
        case .video: return .video
        case .alarm: return .alarm
        }
    }
}
