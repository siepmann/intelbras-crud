import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class StatusViewTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 300)

    // MARK: - Snapshots

    func test_view_withLoading_shouldMatchSnapshot() {
        // Given / When
        let sut = StatusView(kind: .loading)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withEmpty_shouldMatchSnapshot() {
        // Given / When
        let sut = StatusView(kind: .empty(message: "Nenhum dispositivo encontrado"))

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withErrorAndRetry_shouldMatchSnapshot() {
        // Given / When
        let sut = StatusView(kind: .error(message: "Sem conexão com o servidor"), onRetry: {})

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withErrorInDarkMode_shouldMatchSnapshot() {
        // Given / When
        let sut = StatusView(kind: .error(message: "Sem conexão com o servidor"), onRetry: {})

        // Then
        assertSnapshot(matching: sut, size: size, style: .dark)
    }
}
