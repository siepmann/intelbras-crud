@testable import IntelbrasDevices

final class DeviceFormServiceSpy: DeviceFormService {
    var validationResult: [DeviceFormField: DeviceFormIssue] = [:]
    var createError: Error?
    var loadResult: Result<DeviceFormInput, Error> = .success(DeviceFormInput())
    var updateError: Error?
    var result: WriteResult = .synced
    private(set) var createdInputs: [DeviceFormInput] = []
    private(set) var updates: [(id: String, input: DeviceFormInput)] = []

    func validate(_ input: DeviceFormInput) -> [DeviceFormField: DeviceFormIssue] {
        validationResult
    }

    func create(_ input: DeviceFormInput) async throws -> WriteResult {
        createdInputs.append(input)
        if let createError { throw createError }
        return result
    }

    func load(id: String) async throws -> DeviceFormInput {
        try loadResult.get()
    }

    func update(id: String, input: DeviceFormInput) async throws -> WriteResult {
        updates.append((id, input))
        if let updateError { throw updateError }
        return result
    }
}
