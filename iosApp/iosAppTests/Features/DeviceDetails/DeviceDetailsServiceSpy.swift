@testable import IntelbrasDevices

final class DeviceDetailsServiceSpy: DeviceDetailsService {
    var emissions: [DeviceDetailsModel?] = []
    private(set) var observedIds: [String] = []

    func observeDevice(id: String) -> AsyncStream<DeviceDetailsModel?> {
        observedIds.append(id)
        let emissions = emissions
        return AsyncStream { continuation in
            emissions.forEach { continuation.yield($0) }
            continuation.finish()
        }
    }
}
