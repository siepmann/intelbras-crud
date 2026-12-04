import Foundation
import Testing

@testable import IntelbrasDevices

struct StringsTests {

    // MARK: - Plurals

    @Test func devices_shouldUseSingularForOneAndPluralOtherwise() {
        #expect(Strings.Dashboard.devices(1).string == "1 dispositivo")
        #expect(Strings.Dashboard.devices(0).string == "0 dispositivos")
        #expect(Strings.Dashboard.devices(3).string == "3 dispositivos")
    }

    @Test func pending_shouldUseSingularForOneAndPluralOtherwise() {
        #expect(Strings.Dashboard.pending(1).string == "1 pendente")
        #expect(Strings.Dashboard.pending(2).string == "2 pendentes")
    }

    @Test func failed_shouldUseSingularForOneAndPluralOtherwise() {
        #expect(Strings.Dashboard.failed(1).string == "1 com falha")
        #expect(Strings.Dashboard.failed(4).string == "4 com falha")
    }

    // MARK: - Interpolation

    @Test func interpolatedTexts_shouldIncludeArguments() {
        #expect(Strings.Dashboard.staleData("Sem conexão.").string == "Sem conexão. Mostrando os últimos dados salvos.")
        #expect(Strings.Dashboard.moreActions(for: "Central").string == "Mais ações de Central")
        #expect(Strings.Details.copy("MAC Address").string == "Copiar MAC Address")
        #expect(Strings.Details.copied("MAC Address").string == "MAC Address copiado.")
    }

    // MARK: - Titles

    @Test func filterTitles_shouldMatchEachOption() {
        #expect(DeviceFilterOption.all.title.string == "Todos")
        #expect(DeviceFilterOption.favorites.title.string == "Favoritos")
        #expect(DeviceFilterOption.video.title.string == "Câmeras")
        #expect(DeviceFilterOption.alarm.title.string == "Alarmes")
    }

    @Test func kindTitles_shouldMatchEachKind() {
        #expect(DeviceKind.alarm.title.string == "Alarme")
        #expect(DeviceKind.video.title.string == "Câmera")
    }

    // MARK: - Write result

    @Test func writeResult_synced_shouldReturnDoneMessage() {
        let message = WriteResult.synced.feedback(done: Strings.Form.created, offline: Strings.Sync.savedOffline)

        #expect(message.text == "Dispositivo adicionado.")
        #expect(message.style == .success)
    }

    @Test func writeResult_queued_shouldReturnOfflineMessageWithNotice() {
        let message = WriteResult.queued.feedback(done: Strings.Form.created, offline: Strings.Sync.savedOffline)

        #expect(message.text == "Salvo offline. Será enviado quando houver conexão.")
        #expect(message.style == .success)
    }

    // MARK: - Form issues

    @Test func formIssues_shouldMapToMessages() {
        #expect(DeviceFormIssue.required.message(for: .name) == "Campo obrigatório")
        #expect(DeviceFormIssue.invalidPassword.message(for: .password) == "A senha deve ter 4 ou 6 dígitos")
        #expect(DeviceFormIssue.invalidMac.message(for: .macAddress).hasPrefix("MAC inválido"))
        #expect(DeviceFormIssue.invalidSerial.message(for: .serial) == "O serial deve ter exatamente 13 caracteres")
        #expect(DeviceFormIssue.duplicate.message(for: .macAddress) == "Já existe uma central com esse MAC")
        #expect(DeviceFormIssue.duplicate.message(for: .serial) == "Já existe uma câmera com esse serial")
    }
}
