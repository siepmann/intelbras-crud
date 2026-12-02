import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class FeedbackToastTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 120)

    // MARK: - Snapshots

    func test_view_withSuccess_shouldMatchSnapshot() {
        // Given / When
        let sut = FeedbackToast(message: .success("Dispositivo removido."))

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withError_shouldMatchSnapshot() {
        // Given / When
        let sut = FeedbackToast(message: .error("Sem conexão com a internet."))

        // Then
        assertSnapshot(matching: sut, size: size)
    }
}
