import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class DeviceRowTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 64)

    // MARK: - Snapshots

    func test_view_withAlarm_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .alarm, isFavorite: true)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withVideo_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .video, isFavorite: false)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withLongName_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .video, isFavorite: false, name: "Câmera da garagem dos fundos do prédio B")

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withPendingDevice_shouldShowPendingBadge() {
        // Given / When
        let sut = makeSut(kind: .alarm, isFavorite: false, syncState: .pending)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withFailedDevice_shouldShowFailedBadge() {
        // Given / When
        let sut = makeSut(kind: .alarm, isFavorite: false, syncState: .failed)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    // MARK: - Helpers

    private func makeSut(
        kind: DeviceKind,
        isFavorite: Bool,
        name: String = "Central Sala",
        syncState: DeviceSyncState = .synced
    ) -> some View {
        DeviceRow(
            model: DeviceRowModel(
                id: "1", name: name, subtitle: "AA:BB:CC:DD:EE:FF", kind: kind,
                isFavorite: isFavorite, syncState: syncState
            ),
            onOpen: {},
            onMore: {}
        )
        .padding(.horizontal)
    }
}
