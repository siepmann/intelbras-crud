@testable import IntelbrasDevices

final class DeviceListingSpy: DeviceListing {
    var emissions: [[DeviceRowModel]] = []
    var emissionsForCriteria: ((String, DeviceFilterOption) -> [[DeviceRowModel]])?
    var refreshError: Error?
    private(set) var observedCriteria: [DashboardViewModel.Criteria] = []
    private(set) var refreshCallCount = 0

    func observeDevices(query: String, filter: DeviceFilterOption) -> AsyncStream<[DeviceRowModel]> {
        observedCriteria.append(DashboardViewModel.Criteria(query: query, filter: filter))
        let emissions = emissionsForCriteria?(query, filter) ?? emissions
        return AsyncStream { continuation in
            emissions.forEach { continuation.yield($0) }
            continuation.finish()
        }
    }

    func refresh() async throws {
        refreshCallCount += 1
        if let refreshError { throw refreshError }
    }
}
