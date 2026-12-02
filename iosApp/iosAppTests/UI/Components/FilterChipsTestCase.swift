import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class FilterChipsTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 76)

    // MARK: - Snapshots

    func test_view_withAllSelected_shouldMatchSnapshot() {
        // Given / When
        let sut = FilterChips(selection: .constant(.all)).padding()

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withFavoritesSelected_shouldMatchSnapshot() {
        // Given / When
        let sut = FilterChips(selection: .constant(.favorites)).padding()

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withDarkMode_shouldMatchSnapshot() {
        // Given / When
        let sut = FilterChips(selection: .constant(.video)).padding()

        // Then
        assertSnapshot(matching: sut, size: size, style: .dark)
    }
}
