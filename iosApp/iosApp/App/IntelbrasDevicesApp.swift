import SharedLogic
import SwiftUI

@main
struct IntelbrasDevicesApp: App {
    /// O target de testes roda dentro do app; nele nada de rede nem de Koin.
    private static let isRunningTests = ProcessInfo.processInfo.environment["XCTestConfigurationFilePath"] != nil

    init() {
        guard !Self.isRunningTests else { return }
        let configuration = AppConfiguration.fromBundle()
        #if DEBUG
        let logRequests = true
        #else
        let logRequests = false
        #endif
        SharedLogicIosKt.startSharedLogic(
            baseUrl: configuration.apiBaseURL,
            token: configuration.apiToken,
            logRequests: logRequests
        )
    }

    var body: some Scene {
        WindowGroup {
            if Self.isRunningTests {
                Color.clear
            } else {
                LiveRootView()
            }
        }
    }
}
