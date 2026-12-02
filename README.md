![CI](https://github.com/siepmann/intelbras-crud/actions/workflows/ci.yml/badge.svg?branch=develop)

This is a Kotlin Multiplatform project targeting Android, iOS.

### Configuração da API

A URL base e o token da API não ficam versionados com valor real.

- **iOS:** copie `iosApp/Configuration/Secrets.xcconfig.example` para `iosApp/Configuration/Secrets.xcconfig`
  e preencha `API_TOKEN` (e `API_BASE_URL`, se precisar trocar a URL).
- **Android:** copie as linhas de `local.properties.example` para `local.properties`.

### Fluxo de branches (GitFlow)

- `master`: versão estável. `develop`: integração.
- Cada feature sai de `develop` em `feature/<nome>` e volta por Pull Request para `develop`.
- Todo PR para `develop` (ou `master`) roda o CI: lint, testes do shared e testes do iOS (snapshots no iPhone 17).

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/sharedLogic](./sharedLogic/src) is for the code that will be shared between app targets in the project.
  The most important subfolder is [commonMain](./sharedLogic/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/sharedUI](./sharedUI/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./sharedUI/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./sharedUI/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./sharedUI/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :sharedUI:testAndroidHostTest :sharedLogic:testAndroidHostTest`
- iOS tests: `./gradlew :sharedLogic:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…