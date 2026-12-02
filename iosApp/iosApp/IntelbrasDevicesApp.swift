import SharedLogic
import SwiftUI

@main
struct IntelbrasDevicesApp: App {
    init() {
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
            ContentView()
        }
    }
}
