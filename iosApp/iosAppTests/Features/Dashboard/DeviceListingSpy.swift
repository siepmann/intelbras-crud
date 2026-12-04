@testable import IntelbrasDevices

final class DeviceListingSpy: DeviceListing {
    var emissions: [[DeviceRowModel]] = []
    var emissionsForCriteria: ((String, DeviceFilterOption) -> [[DeviceRowModel]])?
    var refreshError: Error?
    var refreshHandler: (() async throws -> Void)?
    private(set) var observedCriteria: [DashboardViewModel.Criteria] = []
    var deleteError: Error?
    var favoriteError: Error?
    var deleteResult: WriteResult = .synced
    var summaries: [SyncSummaryModel] = []
    var totals: [Int] = []
    var reconnections = AsyncStream<Void> { $0.finish() }
    private(set) var retryCalls: [String] = []
    private(set) var discardCalls: [String] = []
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

    func delete(id: String, kind: DeviceKind) async throws -> WriteResult {
        deleteCalls.append((id, kind))
        if let deleteError { throw deleteError }
        return deleteResult
    }

    func observeTotalCount() -> AsyncStream<Int> {
        let totals = totals
        return AsyncStream { continuation in
            totals.forEach { continuation.yield($0) }
            continuation.finish()
        }
    }

    func observeSyncSummary() -> AsyncStream<SyncSummaryModel> {
        let summaries = summaries
        return AsyncStream { continuation in
            summaries.forEach { continuation.yield($0) }
            continuation.finish()
        }
    }

    func observeReconnections() -> AsyncStream<Void> {
        reconnections
    }

    func retrySync(id: String) async {
        retryCalls.append(id)
    }

    func discardChanges(id: String) async {
        discardCalls.append(id)
    }

    func refresh() async throws {
        refreshCallCount += 1
        if let refreshHandler { try await refreshHandler() }
        if let refreshError { throw refreshError }
    }
}
