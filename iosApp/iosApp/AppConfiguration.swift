import Foundation

/// Valores injetados pelos `.xcconfig` via Info.plist; o token nunca fica no código.
struct AppConfiguration {
    let apiBaseURL: String
    let apiToken: String

    static func fromBundle(_ bundle: Bundle = .main) -> AppConfiguration {
        AppConfiguration(
            apiBaseURL: bundle.object(forInfoDictionaryKey: "API_BASE_URL") as? String ?? "",
            apiToken: bundle.object(forInfoDictionaryKey: "API_TOKEN") as? String ?? ""
        )
    }
}
