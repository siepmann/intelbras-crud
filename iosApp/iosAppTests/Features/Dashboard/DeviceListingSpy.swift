@testable import IntelbrasDevices

final class DeviceListingSpy: DeviceListing {
    var emissions: [[DeviceRowModel]] = []
    var emissionsForCriteria: ((String, DeviceFilterOption) -> [[DeviceRowModel]])?
    var refreshError: Error?
    private(set) var observedCriteria: [DashboardViewModel.Criteria] = []
    var deleteError: Error?
    var favoriteError: Error?
    private(set) var deleteCalls: [(id: String, kind: DeviceKind)] = []
    private(set) var refreshCallCount = 0
    private(set) var favoriteCalls: [(id: String, isFavorite: Bool)] = []

    func observeDevices(query: String, filter: DeviceFilterOption) -> AsyncStream<[DeviceRowModel]> {
        observedCriteria.append(DashboardViewModel.Criteria(query: query, filter: filter))
        let emissions = emissionsForCriteria?(query, filter) ?? emissions
        return AsyncStream { continuation in
            emissions.forEach { continuation.yield($0) }
            continuation.finish()
        }
    }

    func setFavorite(id: String, isFavorite: Bool) async throws {
        favoriteCalls.append((id, isFavorite))
        if let favoriteError { throw favoriteError }
    }

    func delete(id: String, kind: DeviceKind) async throws {
        deleteCalls.append((id, kind))
        if let deleteError { throw deleteError }
    }

    func refresh() async throws {
        refreshCallCount += 1
        if let refreshError { throw refreshError }
    }
}
