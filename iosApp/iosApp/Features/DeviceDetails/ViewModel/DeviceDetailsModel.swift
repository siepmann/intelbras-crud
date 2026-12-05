import Foundation

struct DeviceDetailRow: Equatable, Identifiable {
    let label: String
    let value: String
    var isCopyable = false

    var id: String { label }
}

struct DeviceDetailsModel: Equatable {
    let name: String
    let kind: DeviceKind
    let rows: [DeviceDetailRow]
}
