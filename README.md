![CI](https://github.com/siepmann/intelbras-crud/actions/workflows/ci.yml/badge.svg?branch=develop)

# Intelbras Devices

App de gerenciamento de dispositivos (centrais de alarme e câmeras) do case técnico da Intelbras.
A lógica de negócio, a rede e o banco local ficam em **Kotlin Multiplatform**; a interface do iOS é **SwiftUI nativa** e a do Android é **Jetpack Compose**.

- **iOS:** completo (listar, buscar, filtrar, favoritar, criar, editar, excluir, detalhes e fila offline).
- **Android:** mesmas telas e fluxos do iOS (dashboard, formulário, detalhes, feedback e indicadores offline), com testes unitários e de snapshot (Roborazzi). Validado em aparelho físico.

## Setup

### Requisitos

- macOS com **Xcode** recente (alvo iOS 16+) e simulador instalado.
- **JDK 21**.
- **Android Studio** (só para a parte Android).
- SwiftLint: `brew install swiftlint`.
- Dica: `brew install kdoctor && kdoctor` confere se o ambiente KMP está completo.

### URL da API e token

O token **não é versionado**; a URL padrão já está no projeto.

- **iOS:** copie `iosApp/Config/Secrets.xcconfig.example` para `iosApp/Config/Secrets.xcconfig`
  (ignorado pelo git) e preencha `API_TOKEN`.
- **Android:** copie as linhas de `local.properties.example` para `local.properties` (ignorado pelo git).

Sem token o app abre, mas as chamadas à API falham e a tela mostra o erro. O CI roda sem token, pois os testes
não chamam a API real.

## Como rodar

### iOS

1. Crie o `Secrets.xcconfig`.
2. Abra `iosApp/iosApp.xcodeproj` no Xcode e rode o esquema `iosApp`.
3. O Xcode executa o Gradle (`embedAndSignAppleFrameworkForXcode`) para compilar o módulo compartilhado; a
   primeira build é demorada.

Se o app foi instalado antes com outro esquema de banco, apague-o do simulador.

### Android

```
./gradlew :androidApp:assembleDebug
```

## Arquitetura

```
shared/              Kotlin Multiplatform (Android + iOS)
  models/            Modelos, erros e DeviceValidator
  repository/        Contratos (DeviceRepository, OfflineSync), repositório local-first, fila offline e sincronizador
    local/           Room (SQLite): entidades e DAOs
    remote/          Ktor: API, DTOs, cliente HTTP e tradução de erros
  di/                Koin e configuração da API
iosApp/iosApp/       SwiftUI nativo
  App/               Ponto de entrada e configuração
  Coordinator/       AppCoordinator (navegação) e RootView
  Features/          Dashboard, DeviceForm e DeviceDetails
    <feature>/       Views, ViewModel e Repository (adaptador do Kotlin)
  UI/                Componentes, feedback, tema e Strings (textos)
androidApp/          Jetpack Compose
  coordinator/       AppCoordinator (navegação) e RootView
  features/          dashboard, form e details
    <feature>/       view, viewmodel e repository (adaptador do Kotlin)
  ui/                Componentes, feedback e tema; textos em res/values/strings.xml
```

```mermaid
flowchart LR
    View[SwiftUI / Compose] --> VM[ViewModel]
    VM --> Service[Adaptadores da plataforma]
    Service --> Repo[DeviceRepository - Kotlin]
    Repo --> DB[(Room)]
    Repo --> API[Ktor / API]
    Sync[PendingOperationSyncer] --> DB
    Sync --> API
```

- **MVVM-C nas duas plataformas.** Cada tela tem uma view sem lógica e um `ViewModel`. O `AppCoordinator` cuida
  da navegação e injeta as dependências por construtor.
- **O banco local é a fonte de verdade.** As telas observam o Room por `Flow`. No iOS, o SKIE expõe o `Flow`
  como `AsyncSequence`, e os adaptadores Swift o convertem em `AsyncStream` com os modelos da UI. A API só
  alimenta o banco (`refresh`) e recebe as escritas.
- **Regras compartilhadas.** Validação (`DeviceValidator`), tratamento de erros e sincronização existem uma
  vez, no Kotlin. Os textos ficam em cada plataforma (`UI/Strings.swift` no iOS, `res/values/strings.xml` no Android); o módulo compartilhado expõe só
  erros tipados.
- **Adaptadores finos** isolam os ViewModels do módulo compartilhado e são trocados por *spies* (iOS) ou *fakes*
  (Android) nos testes.

## Como os favoritos sobrevivem à sincronização

Favorito é um dado **só local**: a API não tem esse campo.

- `is_favorite` existe apenas no Room.
- `refresh()` faz *upsert* por `id` (`ON CONFLICT DO UPDATE`) atualizando só os campos do servidor, então o
  favorito permanece.
- Dispositivo criado offline recebe um `id` local; quando o servidor devolve o `id` definitivo,
  `replaceKeepingFavorite` troca o `id` copiando o favorito.
- Linhas com escrita pendente não são sobrescritas pelo `refresh`.

## Busca e dados digitados

- Nome, serial e usuário são aparados, e o MAC é salvo e enviado sem separadores, em maiúsculas.
- A busca encontra o MAC digitado com ou sem `:` e `-`.

## Fila offline

Escritas (criar, editar, excluir) tentam a API primeiro; se falharem **por falta de rede**, entram numa fila. Outros
erros, inclusive tempo esgotado, aparecem na hora e nada é salvo: o servidor pode ter recebido o pedido.

- A UI atualiza na hora e marca o item como **pendente**.
- Há uma operação por dispositivo, sem *payload*: o conteúdo é lido da linha do banco. Edições seguidas viram
  um só envio, inclusive as feitas enquanto o envio está em andamento.
- O `PendingOperationSyncer` envia em ordem na abertura do app com rede, quando a conexão volta e logo após uma
  escrita enfileirada se houver rede.
- Ao voltar ao dashboard ou recuperar a conexão, a lista é atualizada e o aviso de dados desatualizados some.
- **Limitação do simulador iOS:** o monitor de rede percebe a queda, mas não o retorno. Nele a fila só é enviada
  ao reabrir o app.
- Sem rede, com tempo esgotado ou token recusado, a rodada para sem perder nada. Outros erros inesperados têm até
  3 tentativas.
- Numa criação ou edição, conflito (`409`) e outras recusas viram **falha**; o usuário escolhe **tentar
  novamente** ou **descartar**. Uma exclusão recusada é abandonada, e o dispositivo volta à lista.
- Descartar uma criação remove o dispositivo. Descartar uma edição traz os dados do servidor na próxima
  atualização com rede; até lá, o texto local continua na tela.
- Excluir algo que já não existe (`404`) conta como concluído.
- O dashboard mostra o total de dispositivos e os contadores de pendentes e falhas.

## Bibliotecas

| Uso | Biblioteca |
| --- | --- |
| Rede | Ktor, kotlinx.serialization |
| Banco local | Room (KMP) |
| Injeção de dependência | Koin |
| Concorrência | kotlinx.coroutines |
| Ponte Kotlin ↔ Swift | SKIE |
| Testes Kotlin | kotlin.test, ktor-client-mock, coroutines-test |
| Testes iOS | Swift Testing, XCTest, swift-snapshot-testing |
| Qualidade | ktlint, detekt, SwiftLint |

Versões em `gradle/libs.versions.toml`.

## Testes e qualidade

```
./gradlew :shared:iosSimulatorArm64Test
./gradlew :androidApp:testDebugUnitTest
./gradlew :androidApp:verifyRoborazziDebug
./gradlew :shared:ktlintCheck :shared:detekt
./gradlew :androidApp:ktlintCheck :androidApp:detekt
cd iosApp && swiftlint lint --strict
```

Testes do Android:

- **Unitários:** `./gradlew :androidApp:testDebugUnitTest` (ViewModels e coordenador, com *fakes* e Robolectric).
- **Screenshots (Roborazzi):** `./gradlew :androidApp:verifyRoborazziDebug` compara com as imagens de referência em
  `androidApp/src/test/snapshots/` (tolerância de 1%). Para gravar ou atualizar as imagens, rode
  `./gradlew :androidApp:recordRoborazziDebug`.

Testes do iOS: rode o esquema `iosApp` (⌘U) no Xcode, em um **iPhone 17**.

- **Unitários:** validação, repositório, fila e sincronizador (Kotlin); ViewModels e coordenador (Swift, com
  *spies*).
- **Snapshots:** imagens de referência em `iosApp/Snapshots/`, geradas no iPhone 17. Imagem ausente é gravada
  na primeira execução e o teste falha nessa rodada; rode de novo para confirmar. A comparação usa precisão de
  93% para absorver pequenas diferenças entre versões do iOS.

## Fluxo de branches e CI

GitFlow simplificado: `master` é a versão estável e `develop` a integração. Features saem de `develop` em
`feature/<nome>` (correções em `fix/<nome>`) e voltam por Pull Request.

Todo PR para `develop`, `master` ou `epic/**` roda `.github/workflows/ci.yml`, que executa só os jobs afetados
pelos arquivos alterados:

- **Shared:** ktlint, detekt e testes do módulo compartilhado.
- **iOS:** SwiftLint e a suíte do app, incluindo snapshots, no simulador do iPhone 17.
- **Android:** ktlint, detekt, testes unitários e verificação dos snapshots.

## Trade-offs

- **UI nativa em vez de Compose Multiplatform.** Mantém a experiência de cada plataforma, ao custo de escrever
  cada tela duas vezes; as regras ficam compartilhadas.
- **Textos por plataforma.** Evita acoplar o Kotlin à localização, mas os textos existem uma vez por app.
- **Uma operação por dispositivo, sem *payload*.** Simplifica a fila, mas não há histórico nem resolução de
  conflito por campo.
- **`refresh` completo.** A API não tem paginação nem *delta*; a lista inteira é baixada. Adequado ao volume do
  case, não a milhares de itens.
- **Segredos fora do repositório.** Exige um passo manual de setup.
- **Senhas em texto no banco local.** O app precisa reenviá-las ao editar e sincronizar; o banco está no
  *sandbox* do app e fora do backup, mas não é criptografado.
- **Token embutido no app.** Fica fora do repositório, mas vai no binário e pode ser extraído. Em produção, o
  app falaria com um backend que guarda o token.
- **Sem modo escuro.** Removido para manter o escopo.
- **Snapshots presos a um simulador.** Protegem contra regressões visuais, mas podem exigir regravação quando
  o iOS mudar.

## Pendências

- **iOS sem validação em aparelho:** o app iOS não foi testado em dispositivo físico.
- **Conflito `409`:** coberto por testes com servidor simulado, mas não verificado no servidor real.
- **Cobertura:** o CI só roda os testes e não gera relatório de cobertura, então não há número nem mínimo
  exigido no PR. A composição do app (`IntelbrasDevicesApp`, `RootView`) e os adaptadores Kotlin ↔ Swift
  (`SharedDeviceListing`, `FormService`, `DetailsService`) não têm teste unitário: testá-los exigiria um fake do
  repositório em Kotlin, e hoje só são exercitados manualmente no app.
- **Localização:** textos em português, sem catálogo `.xcstrings`; plurais tratados em código.

## Licenças

A fonte **Open Sans** é distribuída sob a SIL Open Font License 1.1, em
[licenses/OpenSans-OFL.txt](licenses/OpenSans-OFL.txt).
