import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class SearchBarTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 76)

    // MARK: - Snapshots

    func test_view_withEmptyText_shouldMatchSnapshot() {
        // Given / When
        let sut = SearchBar(text: .constant("")).padding()

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withText_shouldShowClearButtonAndMatchSnapshot() {
        // Given / When
        let sut = SearchBar(text: .constant("sala")).padding()

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withDarkMode_shouldMatchSnapshot() {
        // Given / When
        let sut = SearchBar(text: .constant("sala")).padding()

        // Then
        assertSnapshot(matching: sut, size: size, style: .dark)
    }
}
