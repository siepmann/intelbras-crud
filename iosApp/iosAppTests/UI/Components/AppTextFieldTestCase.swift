import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class AppTextFieldTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 110)

    // MARK: - Snapshots

    func test_view_withEmptyText_shouldShowTitleInsideField() {
        // Given / When
        let sut = makeSut(text: "")

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withText_shouldFloatTitleOverBorder() {
        // Given / When
        let sut = makeSut(text: "Central Sala")

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withError_shouldShowMessageBelowField() {
        // Given / When
        let sut = makeSut(text: "", error: "Informe o nome")

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withSecureText_shouldHideCharacters() {
        // Given / When
        let sut = makeSut(text: "segredo", isSecure: true, isRevealed: false)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withSecureTextRevealed_shouldShowCharacters() {
        // Given / When
        let sut = makeSut(text: "segredo", isSecure: true, isRevealed: true)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    // MARK: - Helpers

    private func makeSut(
        text: String,
        error: String? = nil,
        isSecure: Bool = false,
        isRevealed: Bool = true
    ) -> some View {
        AppTextField(
            title: Strings.Form.name,
            text: .constant(text),
            error: error,
            isSecure: isSecure,
            isRevealed: .constant(isRevealed)
        )
        .padding()
    }
}
