import SharedLogic

/// Contrato entre a tela de informações e o módulo compartilhado; `nil` significa dispositivo inexistente.
protocol DeviceDetailsService {
    func observeDevice(id: String) -> AsyncStream<DeviceDetailsModel?>
}

struct SharedDeviceDetailsService: DeviceDetailsService {
    private let repository: DeviceRepository

    init(repository: DeviceRepository = SharedLogicIosKt.sharedDeviceRepository()) {
        self.repository = repository
    }

    func observeDevice(id: String) -> AsyncStream<DeviceDetailsModel?> {
        let repository = repository
        return AsyncStream { continuation in
            let task = Task {
                for await device in repository.observeDevice(id: id) {
                    continuation.yield(device.map(Self.makeModel))
                }
                continuation.finish()
            }
            continuation.onTermination = { _ in task.cancel() }
        }
    }

    private static func makeModel(from device: Device) -> DeviceDetailsModel {
        switch onEnum(of: device) {
        case .alarm(let alarm):
            return DeviceDetailsModel(
                name: alarm.name,
                kind: .alarm,
                rows: [
                    DeviceDetailRow(label: Strings.Details.type.string, value: Strings.Kind.alarm.string),
                    DeviceDetailRow(
                        label: Strings.Details.macAddress.string,
                        value: DeviceValidator.shared.formatMac(mac: alarm.macAddress),
                        isCopyable: true
                    )
                ]
            )
        case .video(let video):
            return DeviceDetailsModel(
                name: video.name,
                kind: .video,
                rows: [
                    DeviceDetailRow(label: Strings.Details.type.string, value: Strings.Kind.videoType.string),
                    DeviceDetailRow(label: Strings.Form.serial.string, value: video.serial, isCopyable: true),
                    DeviceDetailRow(label: Strings.Form.username.string, value: video.username)
                ]
            )
        }
    }
}
