import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class ConfirmationDialogTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 500)

    // MARK: - Snapshots

    func test_view_withDeleteMessage_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSUT(isBusy: false)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_whenBusy_shouldShowProgressOnConfirm() {
        // Given / When
        let sut = makeSUT(isBusy: true)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    // MARK: - Helpers

    private func makeSUT(isBusy: Bool) -> ConfirmationDialog {
        ConfirmationDialog(
            title: "Remover dispositivo?",
            message: "Você tem certeza que deseja remover este dispositivo?",
            isBusy: isBusy,
            onConfirm: {},
            onCancel: {}
        )
    }
}
