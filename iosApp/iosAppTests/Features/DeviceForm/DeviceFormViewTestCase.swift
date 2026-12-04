import SwiftUI
import XCTest

@testable import IntelbrasDevices

@MainActor
final class DeviceFormViewTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 600)
    private let spy = DeviceFormServiceSpy()

    // MARK: - Snapshots

    func test_view_withEmptyAlarm_shouldMatchSnapshot() {
        // Given / When
        let sut = DeviceFormView(viewModel: DeviceFormViewModel(service: spy))

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withInvalidFields_shouldShowFieldErrors() async {
        // Given
        spy.validationResult = [.name: .required, .macAddress: .invalidMac, .password: .invalidPassword]
        let viewModel = DeviceFormViewModel(service: spy)

        // When
        await viewModel.submit()

        // Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_withInvalidSerial_shouldShowSerialError() async {
        // Given
        spy.validationResult = [.serial: .invalidSerial]
        let viewModel = DeviceFormViewModel(service: spy)
        viewModel.input.kind = .video
        viewModel.input.serial = "SN-INVÁLIDO"

        // When
        await viewModel.submit()

        // Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_withVideoFilled_shouldShowVideoFields() {
        // Given
        let viewModel = DeviceFormViewModel(service: spy)
        viewModel.input = DeviceFormInput(
            kind: .video, name: "Câmera Garagem", serial: "SN-998", username: "admin", password: "segredo"
        )

        // When
        let sut = DeviceFormView(viewModel: viewModel)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withPasswordRevealed_shouldShowPasswordText() {
        // Given
        let viewModel = DeviceFormViewModel(service: spy)
        viewModel.input = DeviceFormInput(kind: .alarm, name: "Central Sala", macAddress: "AA:BB", password: "1234")
        viewModel.isPasswordVisible = true

        // When
        let sut = DeviceFormView(viewModel: viewModel)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withDuplicateMac_shouldShowConflictOnMac() async {
        // Given
        spy.createError = DeviceFormError.conflict(.macAddress)
        let viewModel = DeviceFormViewModel(service: spy)
        await viewModel.submit()

        // When / Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_withEmptyVideo_shouldShowFieldErrors() async {
        // Given
        spy.validationResult = [.name: .required, .serial: .required, .username: .required, .password: .required]
        let viewModel = DeviceFormViewModel(service: spy)
        viewModel.input.kind = .video
        await viewModel.submit()

        // When / Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_whenSubmitFails_shouldShowGeneralError() async {
        // Given
        spy.createError = DeviceFormError.failure("Sem conexão com o servidor")
        let viewModel = DeviceFormViewModel(service: spy)
        await viewModel.submit()

        // When / Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_inEditModeWithAlarm_shouldShowPrefilledFieldsWithoutKindPicker() async {
        // Given
        spy.loadResult = .success(DeviceFormInput(
            kind: .alarm, name: "Central Sala", macAddress: "AA:BB:CC:DD:EE:FF", password: "123456"
        ))
        let viewModel = DeviceFormViewModel(service: spy, mode: .edit(id: "1"))
        await viewModel.load()

        // When / Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_inEditModeWhenLoadFails_shouldShowError() async {
        // Given
        spy.loadResult = .failure(DeviceFormError.failure("Dispositivo não encontrado"))
        let viewModel = DeviceFormViewModel(service: spy, mode: .edit(id: "1"))
        await viewModel.load()
        await viewModel.submit()

        // When / Then
        assertSnapshot(matching: DeviceFormView(viewModel: viewModel), size: size)
    }

    func test_view_inEditModeWithVideo_shouldShowPrefilledFieldsWithoutKindPicker() async {
        // Given
        spy.loadResult = .success(DeviceFormInput(
            kind: .video, name: "Câmeras", serial: "ABCDE123456789", username: "Admin", password: "123456"
        ))
        let viewModel = DeviceFormViewModel(service: spy, mode: .edit(id: "1"))
        await viewModel.load()

        // When
        let sut = DeviceFormView(viewModel: viewModel)

        // Then
        assertSnapshot(matching: sut, size: size)
    }
}
