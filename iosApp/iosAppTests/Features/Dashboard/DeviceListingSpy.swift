@testable import IntelbrasDevices

final class DeviceListingSpy: DeviceListing {
    var emissions: [[DeviceRowModel]] = []
    var refreshError: Error?
    private(set) var refreshCallCount = 0

    func observeDevices() -> AsyncStream<[DeviceRowModel]> {
        let emissions = emissions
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
