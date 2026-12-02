import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class DeviceActionsSheetTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 340)

    // MARK: - Snapshots

    func test_view_withNotFavorite_shouldShowFavoriteAction() {
        // Given / When
        let sut = DeviceActionsSheet(device: makeDevice(isFavorite: false), onSelect: { _ in })

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withFavorite_shouldShowRemoveFavoriteAction() {
        // Given / When
        let sut = DeviceActionsSheet(device: makeDevice(isFavorite: true), onSelect: { _ in })

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withFailedDevice_shouldShowRetryAndDiscardActions() {
        // Given / When
        let sut = DeviceActionsSheet(device: makeDevice(isFavorite: false, syncState: .failed), onSelect: { _ in })

        // Then
        assertSnapshot(matching: sut, size: CGSize(width: 393, height: 452))
    }

    // MARK: - Helpers

    private func makeDevice(isFavorite: Bool, syncState: DeviceSyncState = .synced) -> DeviceRowModel {
        DeviceRowModel(
            id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: isFavorite,
            syncState: syncState
        )
    }
}
