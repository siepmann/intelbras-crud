import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

struct UserMessageTests {

    private func wrap(_ error: DeviceError) -> NSError {
        NSError(domain: "KotlinException", code: 0, userInfo: ["KotlinException": error])
    }

    @Test func text_forEachDeviceError_shouldBeLocalized() {
        #expect(UserMessage.text(for: wrap(DeviceError.Network(cause: nil))) == "Sem conexão com a internet.")
        #expect(UserMessage.text(for: wrap(DeviceError.Timeout(cause: nil))) == "O servidor demorou para responder.")
        #expect(UserMessage.text(for: wrap(DeviceError.Unauthorized())) == "Token de acesso inválido.")
        #expect(UserMessage.text(for: wrap(DeviceError.NotFound())) == "Dispositivo não encontrado.")
        #expect(UserMessage.text(for: wrap(DeviceError.Unknown(cause: nil))) == "Ocorreu um erro inesperado.")
    }

    @Test func text_forConflict_shouldNameTheDuplicatedField() {
        #expect(
            UserMessage.text(for: wrap(DeviceError.Conflict(field: .macAddress)))
                == "Já existe um dispositivo com esse MAC Address."
        )
        #expect(
            UserMessage.text(for: wrap(DeviceError.Conflict(field: .serial)))
                == "Já existe um dispositivo com esse número de série."
        )
        #expect(
            UserMessage.text(for: wrap(DeviceError.Conflict(field: nil)))
                == "Já existe um dispositivo com esse identificador."
        )
    }

    @Test func text_forForeignError_shouldBeGeneric() {
        let error = NSError(domain: "x", code: 1, userInfo: [NSLocalizedDescriptionKey: "interno"])

        #expect(UserMessage.text(for: error) == "Ocorreu um erro inesperado.")
    }
}

@MainActor
struct FeedbackCenterTests {

    @Test func show_shouldExposeMessageUntilDismissed() {
        // Given
        let sut = FeedbackCenter()
        let message = FeedbackMessage.success("Ok")

        // When
        sut.show(message)

        // Then
        #expect(sut.current == message)
        sut.dismiss(message)
        #expect(sut.current == nil)
    }

    @Test func dismiss_withStaleMessage_shouldKeepTheNewerOne() {
        // Given
        let sut = FeedbackCenter()
        let old = FeedbackMessage.success("Antigo")
        let new = FeedbackMessage.error("Novo")
        sut.show(old)
        sut.show(new)

        // When
        sut.dismiss(old)

        // Then
        #expect(sut.current == new)
    }
}
