import Foundation
import Testing

@testable import IntelbrasDevices

@MainActor
struct DeviceFormViewModelTests {

    // MARK: - Properties

    private let spy = DeviceFormServiceSpy()

    // MARK: - Submit

    @Test func submit_withInvalidFields_shouldShowErrorsAndNotCreate() async {
        // Given
        spy.validationResult = [.name: .required, .macAddress: .invalidMac]
        let sut = DeviceFormViewModel(service: spy)

        // When
        await sut.submit()

        // Then
        #expect(spy.createdInputs.isEmpty)
        #expect(sut.errorMessage(for: .name) == "Campo obrigatório")
        #expect(sut.errorMessage(for: .macAddress)?.contains("MAC inválido") == true)
        #expect(sut.errorMessage(for: .password) == nil)
    }

    @Test func submit_withInvalidSerial_shouldShowSerialErrorAndNotCreate() async {
        // Given
        spy.validationResult = [.serial: .invalidSerial]
        let sut = DeviceFormViewModel(service: spy)
        sut.input.kind = .video
        sut.input.serial = "SN-INVÁLIDO"

        // When
        await sut.submit()

        // Then
        #expect(spy.createdInputs.isEmpty)
        #expect(sut.errorMessage(for: .serial) == "O serial deve ter exatamente 13 caracteres")
    }

    @Test func submit_withValidInput_shouldCreateAndNotifySaved() async {
        // Given
        var saved = 0
        var feedback: [FeedbackMessage] = []
        let sut = DeviceFormViewModel(
            service: spy, onFeedback: { feedback.append($0) }, onSaved: { saved += 1 }
        )
        sut.input.name = "Central Sala"

        // When
        await sut.submit()

        // Then
        #expect(spy.createdInputs.map(\.name) == ["Central Sala"])
        #expect(saved == 1)
        #expect(feedback.map(\.text) == ["Dispositivo adicionado."])
        #expect(sut.isSaving == false)
    }

    @Test func submit_whenSavedOffline_shouldWarnItWillBeSentLater() async {
        // Given
        spy.result = .queued
        var feedback: [FeedbackMessage] = []
        let sut = DeviceFormViewModel(service: spy, onFeedback: { feedback.append($0) })
        sut.input.name = "Central Sala"

        // When
        await sut.submit()

        // Then
        #expect(feedback.map(\.text) == ["Salvo offline. Será enviado quando houver conexão."])
    }

    @Test func submit_whenServerReportsConflict_shouldShowDuplicateOnFieldAndStay() async {
        // Given
        var saved = 0
        spy.createError = DeviceFormError.conflict(.macAddress)
        let sut = DeviceFormViewModel(service: spy, onSaved: { saved += 1 })

        // When
        await sut.submit()

        // Then
        #expect(sut.errorMessage(for: .macAddress) == "Já existe uma central com esse MAC")
        #expect(saved == 0)
        #expect(sut.isSaving == false)
    }

    @Test func submit_whenServerReportsSerialConflict_shouldShowSerialMessage() async {
        // Given
        spy.createError = DeviceFormError.conflict(.serial)
        let sut = DeviceFormViewModel(service: spy)
        sut.input.kind = .video

        // When
        await sut.submit()

        // Then
        #expect(sut.errorMessage(for: .serial) == "Já existe uma câmera com esse serial")
    }

    @Test func submit_whenNetworkFails_shouldShowGeneralErrorAndKeepInput() async {
        // Given
        spy.createError = DeviceFormError.failure("Sem conexão com o servidor")
        let sut = DeviceFormViewModel(service: spy)
        sut.input.name = "Central Sala"

        // When
        await sut.submit()

        // Then
        #expect(sut.submitError == "Sem conexão com o servidor")
        #expect(sut.input.name == "Central Sala")
    }

    // MARK: - Editing

    @Test func editingField_shouldClearOnlyItsOwnError() async {
        // Given
        spy.validationResult = [.name: .required, .password: .invalidPassword]
        let sut = DeviceFormViewModel(service: spy)
        await sut.submit()

        // When
        sut.input.name = "Central"

        // Then
        #expect(sut.errorMessage(for: .name) == nil)
        #expect(sut.errorMessage(for: .password) == "A senha deve ter 4 ou 6 dígitos")
    }

    @Test func changeKind_shouldClearAllFields() async {
        // Given
        let sut = DeviceFormViewModel(service: spy)

        // When
        sut.input.kind = .video
        sut.input.password = "12a3-4567890"
        sut.input.name = "Sala"
        sut.input.macAddress = "AABBCCDDEEFF"
        sut.input.serial = "12h3vmn123"
        sut.input.username = "admin"

        sut.input.kind = .alarm

        // Then
        #expect(sut.input.password.isEmpty)
        #expect(sut.input.name.isEmpty)
        #expect(sut.input.macAddress.isEmpty)
        #expect(sut.input.serial.isEmpty)
        #expect(sut.input.username.isEmpty)
    }

    @Test func changingKind_shouldClearErrors() async {
        // Given
        spy.validationResult = [.name: .required]
        let sut = DeviceFormViewModel(service: spy)
        await sut.submit()

        // When
        sut.input.kind = .video

        // Then
        #expect(sut.errorMessage(for: .name) == nil)
    }

    // MARK: - Password limit

    @Test func alarmPassword_shouldKeepOnlyDigitsUpToSix() {
        // Given
        let sut = DeviceFormViewModel(service: spy)

        // When
        sut.input.password = "12a3-4567890"

        // Then
        #expect(sut.input.password == "123456")
    }

    @Test func videoPassword_shouldAllowAnyCharactersUpToSixteen() {
        // Given
        let sut = DeviceFormViewModel(service: spy)
        sut.input.kind = .video

        // When
        sut.input.password = "Ab1!@#cdEF234567xyz"

        // Then
        #expect(sut.input.password == "Ab1!@#cdEF234567")
    }

    @Test func alarmPassword_whenTypingBelowLimit_shouldNotShowError() async {
        // Given
        let sut = DeviceFormViewModel(service: spy)

        // When
        sut.input.password = "12"

        // Then
        #expect(sut.errorMessage(for: .password) == nil)
    }

    // MARK: - Shared validation

    @Test func sharedValidation_withEmptyAlarm_shouldRequireNameMacAndPassword() {
        // Given / When
        let issues = SharedDeviceFormService.validate(DeviceFormInput(kind: .alarm))

        // Then
        #expect(issues == [.name: .required, .macAddress: .required, .password: .required])
    }

    @Test func sharedValidation_withInvalidMacAndPassword_shouldReportBoth() {
        // Given
        let input = DeviceFormInput(kind: .alarm, name: "Sala", macAddress: "ZZ:11", password: "12")

        // When
        let issues = SharedDeviceFormService.validate(input)

        // Then
        #expect(issues == [.macAddress: .invalidMac, .password: .invalidPassword])
    }

    @Test func sharedValidation_withMacWithSeparators_shouldBeValid() {
        // Given
        let input = DeviceFormInput(kind: .alarm, name: "Sala", macAddress: "aa:bb:cc:dd:ee:ff", password: "1234")

        // When / Then
        #expect(SharedDeviceFormService.validate(input).isEmpty)
    }

    @Test func sharedValidation_withEmptyVideo_shouldRequireAllFields() {
        // Given / When
        let issues = SharedDeviceFormService.validate(DeviceFormInput(kind: .video))

        // Then
        #expect(issues == [.name: .required, .serial: .required, .username: .required, .password: .required])
    }

    // MARK: - Edit

    private let existing = DeviceFormInput(
        kind: .alarm, name: "Central Sala", macAddress: "AABBCCDDEEFF", password: "1234"
    )

    @Test func load_inEditMode_shouldPrefillInputAndTitle() async {
        // Given
        spy.loadResult = .success(existing)
        let sut = DeviceFormViewModel(service: spy, mode: .edit(id: "1"))

        // When
        await sut.load()

        // Then
        #expect(sut.input == existing)
        #expect(sut.title == "Editar dispositivo")
        #expect(sut.isEditing)
    }

    @Test func load_whenDeviceIsMissing_shouldShowErrorAndNotSave() async {
        // Given
        spy.loadResult = .failure(DeviceFormError.failure("Dispositivo não encontrado"))
        let sut = DeviceFormViewModel(service: spy, mode: .edit(id: "1"))
        await sut.load()

        // When
        await sut.submit()

        // Then
        #expect(sut.submitError == "Dispositivo não encontrado")
        #expect(spy.updates.isEmpty)
    }

    @Test func submit_inEditModeWithoutChanges_shouldCloseWithoutUpdating() async {
        // Given
        var saved = 0
        var feedback: [FeedbackMessage] = []
        spy.loadResult = .success(existing)
        let sut = DeviceFormViewModel(
            service: spy, mode: .edit(id: "1"), onFeedback: { feedback.append($0) }, onSaved: { saved += 1 }
        )
        await sut.load()

        // When
        await sut.submit()

        // Then
        #expect(feedback.isEmpty)
        #expect(spy.updates.isEmpty)
        #expect(saved == 1)
    }

    @Test func submit_inEditModeWithChanges_shouldUpdateById() async {
        // Given
        var saved = 0
        var feedback: [FeedbackMessage] = []
        spy.loadResult = .success(existing)
        let sut = DeviceFormViewModel(
            service: spy, mode: .edit(id: "42"), onFeedback: { feedback.append($0) }, onSaved: { saved += 1 }
        )
        await sut.load()
        sut.input.name = "Central Garagem"

        // When
        await sut.submit()

        // Then
        #expect(spy.updates.map(\.id) == ["42"])
        #expect(feedback.map(\.text) == ["Dispositivo atualizado."])
        #expect(spy.updates.first?.input.name == "Central Garagem")
        #expect(spy.createdInputs.isEmpty)
        #expect(saved == 1)
    }

    @Test func submit_inEditModeWhenServerReportsConflict_shouldShowDuplicateAndStay() async {
        // Given
        var saved = 0
        spy.loadResult = .success(existing)
        spy.updateError = DeviceFormError.conflict(.macAddress)
        let sut = DeviceFormViewModel(service: spy, mode: .edit(id: "1"), onSaved: { saved += 1 })
        await sut.load()
        sut.input.macAddress = "112233445566"

        // When
        await sut.submit()

        // Then
        #expect(sut.errorMessage(for: .macAddress) == "Já existe uma central com esse MAC")
        #expect(saved == 0)
    }
}
