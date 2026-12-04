import Foundation

extension LocalizedStringResource {
    /// Resolve o texto no idioma atual, para quem precisa de `String` (view models e feedbacks).
    var string: String { String(localized: self) }
}

/// Todos os textos do app. As views recebem `LocalizedStringResource` e os view models usam `.string`.
enum Strings {

    enum Common {
        static let confirm: LocalizedStringResource = "Confirmar"
        static let cancel: LocalizedStringResource = "Cancelar"
        static let save: LocalizedStringResource = "Salvar"
        static let retry: LocalizedStringResource = "Tentar novamente"
        static let back: LocalizedStringResource = "Voltar"
        static let close: LocalizedStringResource = "Fechar"
        static let notFound: LocalizedStringResource = "Dispositivo não encontrado."
    }

    enum Dashboard {
        static let title: LocalizedStringResource = "Meus dispositivos"
        static let add: LocalizedStringResource = "Adicionar"
        static let search: LocalizedStringResource = "Pesquisar"
        static let clearSearch: LocalizedStringResource = "Limpar busca"
        static let noResults: LocalizedStringResource = "Nenhum dispositivo encontrado."
        static let empty: LocalizedStringResource = "Nenhum dispositivo cadastrado."
        static let deleteTitle: LocalizedStringResource = "Remover dispositivo?"
        static let deleteMessage: LocalizedStringResource = "Você tem certeza que deseja remover este dispositivo?"

        static func staleData(_ reason: String) -> LocalizedStringResource {
            "\(reason) Mostrando os últimos dados salvos."
        }

        static func moreActions(for name: String) -> LocalizedStringResource { "Mais ações de \(name)" }

        static func devices(_ count: Int) -> LocalizedStringResource {
            count == 1 ? "1 dispositivo" : "\(count) dispositivos"
        }

        static func pending(_ count: Int) -> LocalizedStringResource {
            count == 1 ? "1 pendente" : "\(count) pendentes"
        }

        static func failed(_ count: Int) -> LocalizedStringResource {
            count == 1 ? "1 com falha" : "\(count) com falha"
        }
    }

    enum Filter {
        static let all: LocalizedStringResource = "Todos"
        static let favorites: LocalizedStringResource = "Favoritos"
        static let video: LocalizedStringResource = "Câmeras"
        static let alarm: LocalizedStringResource = "Alarmes"
    }

    enum Kind {
        static let alarm: LocalizedStringResource = "Alarme"
        static let video: LocalizedStringResource = "Câmera"
        static let videoType: LocalizedStringResource = "Vídeo"
    }

    enum Sync {
        static let pending: LocalizedStringResource = "Pendente"
        static let failed: LocalizedStringResource = "Falhou"
        static let willBeSent: LocalizedStringResource = "Será enviado quando houver conexão."
        static let savedOffline: LocalizedStringResource = "Salvo offline."
        static let removedOffline: LocalizedStringResource = "Removido offline."
    }

    enum Action {
        static let info: LocalizedStringResource = "Informações"
        static let edit: LocalizedStringResource = "Editar dispositivo"
        static let retrySync: LocalizedStringResource = "Tentar enviar novamente"
        static let discardChanges: LocalizedStringResource = "Descartar alterações"
        static let favorite: LocalizedStringResource = "Marcar favorito"
        static let unfavorite: LocalizedStringResource = "Remover favorito"
        static let delete: LocalizedStringResource = "Remover dispositivo"
    }

    enum Form {
        static let newDevice: LocalizedStringResource = "Novo dispositivo"
        static let editDevice: LocalizedStringResource = "Editar dispositivo"
        static let deviceType: LocalizedStringResource = "Tipo de dispositivo"
        static let name: LocalizedStringResource = "Nome"
        static let macAddress: LocalizedStringResource = "Endereço MAC"
        static let password: LocalizedStringResource = "Senha"
        static let serial: LocalizedStringResource = "Número de série"
        static let username: LocalizedStringResource = "Usuário"
        static let hidePassword: LocalizedStringResource = "Ocultar senha"
        static let showPassword: LocalizedStringResource = "Mostrar senha"
        static let created: LocalizedStringResource = "Dispositivo adicionado."
        static let updated: LocalizedStringResource = "Dispositivo atualizado."
        static let deleted: LocalizedStringResource = "Dispositivo removido."
        static let required: LocalizedStringResource = "Campo obrigatório"
        static let invalidMac: LocalizedStringResource =
            "MAC inválido. Use 12 caracteres hexadecimais, como AA:BB:CC:DD:EE:FF"
        static let invalidPassword: LocalizedStringResource = "A senha deve ter 4 ou 6 dígitos"
        static let invalidSerial: LocalizedStringResource = "O serial deve ter exatamente 13 caracteres"
        static let duplicateMac: LocalizedStringResource = "Já existe uma central com esse MAC"
        static let duplicateSerial: LocalizedStringResource = "Já existe uma câmera com esse serial"
    }

    enum Details {
        static let title: LocalizedStringResource = "Informações"
        static let active: LocalizedStringResource = "Ativo"
        static let type: LocalizedStringResource = "Tipo"
        static let macAddress: LocalizedStringResource = "MAC Address"

        static func copy(_ label: String) -> LocalizedStringResource { "Copiar \(label)" }
        static func copied(_ label: String) -> LocalizedStringResource { "\(label) copiado." }
    }

    enum Error {
        static let network: LocalizedStringResource = "Sem conexão com a internet."
        static let timeout: LocalizedStringResource = "O servidor demorou para responder."
        static let unauthorized: LocalizedStringResource = "Token de acesso inválido."
        static let unknown: LocalizedStringResource = "Ocorreu um erro inesperado."
        static let conflictMac: LocalizedStringResource = "Já existe um dispositivo com esse MAC Address."
        static let conflictSerial: LocalizedStringResource = "Já existe um dispositivo com esse número de série."
        static let conflict: LocalizedStringResource = "Já existe um dispositivo com esse identificador."
    }
}
