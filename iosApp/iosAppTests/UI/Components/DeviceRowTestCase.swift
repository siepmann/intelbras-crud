import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class DeviceRowTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 64)

    // MARK: - Snapshots

    func test_view_withFavoriteAlarm_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .alarm, isFavorite: true)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withNonFavoriteVideo_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .video, isFavorite: false)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withDarkMode_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .alarm, isFavorite: true)

        // Then
        assertSnapshot(matching: sut, size: size, style: .dark)
    }

    func test_view_withLongName_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(kind: .video, isFavorite: false, name: "Câmera da garagem dos fundos do prédio B")

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    // MARK: - Helpers

    private func makeSut(kind: DeviceKind, isFavorite: Bool, name: String = "Central Sala") -> some View {
        DeviceRow(
            model: DeviceRowModel(
                id: "1", name: name, subtitle: "AA:BB:CC:DD:EE:FF", kind: kind, isFavorite: isFavorite
            ),
            onToggleFavorite: {}
        )
        .padding(.horizontal)
    }
}
