@testable import IntelbrasDevices

final class DeviceFormServiceSpy: DeviceFormService {
    var validationResult: [DeviceFormField: DeviceFormIssue] = [:]
    var createError: Error?
    var loadResult: Result<DeviceFormInput, Error> = .success(DeviceFormInput())
    var updateError: Error?
    private(set) var createdInputs: [DeviceFormInput] = []
    private(set) var updates: [(id: String, input: DeviceFormInput)] = []

    func validate(_ input: DeviceFormInput) -> [DeviceFormField: DeviceFormIssue] {
        validationResult
    }

    func create(_ input: DeviceFormInput) async throws {
        createdInputs.append(input)
        if let createError { throw createError }
    }

    func load(id: String) async throws -> DeviceFormInput {
        try loadResult.get()
    }

    func update(id: String, input: DeviceFormInput) async throws {
        updates.append((id, input))
        if let updateError { throw updateError }
    }
}
