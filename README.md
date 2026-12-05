![CI](https://github.com/siepmann/intelbras-crud/actions/workflows/ci.yml/badge.svg?branch=develop)

# Intelbras Devices

App de gerenciamento de dispositivos (centrais de alarme e câmeras) do case técnico da Intelbras.
A lógica de negócio, a rede e o banco local ficam em **Kotlin Multiplatform**; a interface do iOS é **SwiftUI nativa** e a do Android é **Jetpack Compose**.

- **iOS:** completo (listar, buscar, filtrar, favoritar, criar, editar, excluir, detalhes e fila offline).
- **Android:** mesmas telas e fluxos do iOS (dashboard, formulário, detalhes, feedback e indicadores offline), com testes unitários e de snapshot (Roborazzi).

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
    View[SwiftUI View] --> VM[ViewModel]
    VM --> Service[Adaptadores Swift]
    Service --> Repo[DeviceRepository - Kotlin]
    Repo --> DB[(Room)]
    Repo --> API[Ktor / API]
    Sync[PendingOperationSyncer] --> DB
    Sync --> API
```

- **MVVM-C no iOS.** Cada tela tem uma `View` sem lógica e um `ViewModel`. O `AppCoordinator` cuida da
  navegação e injeta as dependências por construtor.
- **O banco local é a fonte de verdade.** As telas observam o Room (`Flow`, exposto ao Swift como `AsyncStream`
  pelo SKIE). A API só alimenta o banco (`refresh`) e recebe as escritas.
- **Regras compartilhadas.** Validação (`DeviceValidator`), tratamento de erros e sincronização existem uma
  vez, no Kotlin. Os textos ficam em cada plataforma (`UI/Strings.swift`); o módulo compartilhado expõe só
  erros tipados.
- **Adaptadores finos** isolam o Swift do Kotlin e são trocados por *spies* nos testes.

## Como os favoritos sobrevivem à sincronização

Favorito é um dado **só local**: a API não tem esse campo.

- `is_favorite` existe apenas no Room.
- `refresh()` faz *upsert* por `id` (`ON CONFLICT DO UPDATE`) atualizando só os campos do servidor, então o
  favorito permanece.
- Dispositivo criado offline recebe um `id` local; quando o servidor devolve o `id` definitivo,
  `replaceKeepingFavorite` troca o `id` copiando o favorito.
- Linhas com escrita pendente não são sobrescritas pelo `refresh`.

## Fila offline

Escritas (criar, editar, excluir) tentam a API primeiro; se falharem **por rede**, entram numa fila.

- A UI atualiza na hora e marca o item como **pendente**.
- Há uma operação por dispositivo, sem *payload*: o conteúdo é lido da linha do banco. Edições seguidas viram
  um só envio.
- O `PendingOperationSyncer` envia em ordem quando a conexão volta e na abertura do app com rede.
- Ao voltar ao dashboard ou recuperar a conexão, a lista é atualizada e o aviso de dados desatualizados some.
- **Limitação do simulador iOS:** o monitor de rede percebe a queda, mas não o retorno. Nele a fila só é enviada
  ao reabrir o app.
- Sem rede ou com token recusado, a rodada para sem perder nada. Até 3 tentativas por operação.
- Conflito (`409`) e outras recusas viram **falha**; o usuário escolhe **tentar novamente** ou **descartar**.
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

Todo PR para `develop` ou `master` roda `.github/workflows/ci.yml`:

- **Shared:** ktlint, detekt e testes do módulo compartilhado.
- **iOS:** SwiftLint e a suíte do app, incluindo snapshots, no simulador do iPhone 17.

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
  *sandbox* do app, mas não é criptografado.
- **Sem modo escuro.** Removido para manter o escopo.
- **Snapshots presos a um simulador.** Protegem contra regressões visuais, mas podem exigir regravação quando
  o iOS mudar.

## Pendências

- **iOS sem validação em aparelho:** o app iOS não foi testado em dispositivo físico.
- **Android sem validação em aparelho:** o coordinator tem testes, mas a composição na `MainActivity` (Koin e
  clipboard) e a navegação real não foram exercitadas manualmente em emulador.
- **Conflito `409`:** coberto por testes com servidor simulado, mas não verificado no servidor real.
- **Cobertura:** o CI só roda os testes e não gera relatório de cobertura, então não há número nem mínimo
  exigido no PR. A composição do app (`IntelbrasDevicesApp`, `RootView`) e os adaptadores Kotlin ↔ Swift
  (`SharedDeviceListing`, `FormService`, `DetailsService`) não têm teste unitário: testá-los exigiria um fake do
  repositório em Kotlin, e hoje só são exercitados manualmente no app.
- **Localização:** textos em português, sem catálogo `.xcstrings`; plurais tratados em código.
