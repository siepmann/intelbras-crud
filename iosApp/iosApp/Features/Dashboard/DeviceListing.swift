import SharedLogic

/// Contrato entre o ViewModel e o módulo compartilhado; permite trocar o repositório por um spy nos testes.
protocol DeviceListing {
    func observeDevices(query: String, filter: DeviceFilterOption) -> AsyncStream<[DeviceRowModel]>
    func refresh() async throws
    func setFavorite(id: String, isFavorite: Bool) async throws
    func delete(id: String, kind: DeviceKind) async throws
}

/// Adapta o `DeviceRepository` (Kotlin, via SKIE) para os modelos da UI.
struct SharedDeviceListing: DeviceListing {
    private let repository: DeviceRepository

    init(repository: DeviceRepository = SharedLogicIosKt.sharedDeviceRepository()) {
        self.repository = repository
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

    func delete(id: String, kind: DeviceKind) async throws {
        _ = try await repository.delete(id: id, type: kind == .alarm ? .alarm : .video)
    }

    private static func makeRow(from device: Device) -> DeviceRowModel {
        switch onEnum(of: device) {
        case .alarm(let alarm):
            return DeviceRowModel(
                id: alarm.id,
                name: alarm.name,
                subtitle: DeviceValidator.shared.formatMac(mac: alarm.macAddress),
                kind: .alarm,
                isFavorite: alarm.isFavorite
            )
        case .video(let video):
            return DeviceRowModel(
                id: video.id, name: video.name, subtitle: video.serial, kind: .video, isFavorite: video.isFavorite
            )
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
