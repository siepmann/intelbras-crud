@testable import IntelbrasDevices

final class DeviceFormServiceSpy: DeviceFormService {
    var validationResult: [DeviceFormField: DeviceFormIssue] = [:]
    var createError: Error?
    private(set) var createdInputs: [DeviceFormInput] = []

    func validate(_ input: DeviceFormInput) -> [DeviceFormField: DeviceFormIssue] {
        validationResult
    }

    func create(_ input: DeviceFormInput) async throws {
        createdInputs.append(input)
        if let createError { throw createError }
    }
}
