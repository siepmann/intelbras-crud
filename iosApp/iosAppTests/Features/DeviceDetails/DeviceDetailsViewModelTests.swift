import Foundation
import Testing

@testable import IntelbrasDevices

@MainActor
struct DeviceDetailsViewModelTests {

    // MARK: - Properties

    private let spy = DeviceDetailsServiceSpy()
    private let macRow = DeviceDetailRow(label: "MAC Address", value: "AA:BB:CC:DD:EE:FF", isCopyable: true)

    private var model: DeviceDetailsModel {
        DeviceDetailsModel(name: "Central Sala", kind: .alarm, rows: [macRow])
    }

    // MARK: - Observe

    @Test func state_beforeObserving_shouldBeLoading() {
        // Given / When
        let sut = DeviceDetailsViewModel(id: "1", service: spy)

        // Then
        #expect(sut.state == .loading)
    }

    @Test func observe_withDevice_shouldShowContentForId() async {
        // Given
        spy.emissions = [model]
        let sut = DeviceDetailsViewModel(id: "42", service: spy)

        // When
        await sut.observe()

        // Then
        #expect(sut.state == .content(model))
        #expect(spy.observedIds == ["42"])
    }

    @Test func observe_whenDeviceDisappears_shouldShowNotFound() async {
        // Given
        spy.emissions = [model, nil]
        let sut = DeviceDetailsViewModel(id: "1", service: spy)

        // When
        await sut.observe()

        // Then
        #expect(sut.state == .notFound)
    }

    @Test func observe_whenDeviceIsEdited_shouldShowLatestValues() async {
        // Given
        let edited = DeviceDetailsModel(name: "Central Garagem", kind: .alarm, rows: [macRow])
        spy.emissions = [model, edited]
        let sut = DeviceDetailsViewModel(id: "1", service: spy)

        // When
        await sut.observe()

        // Then
        #expect(sut.state == .content(edited))
    }

    // MARK: - Copy

    @Test func copyValue_shouldCopyValueAndGiveFeedback() {
        // Given
        var copied: [String] = []
        var feedback: [FeedbackMessage] = []
        let sut = DeviceDetailsViewModel(
            id: "1", service: spy, copy: { copied.append($0) }, onFeedback: { feedback.append($0) }
        )

        // When
        sut.copyValue(of: macRow)

        // Then
        #expect(copied == ["AA:BB:CC:DD:EE:FF"])
        #expect(feedback.map(\.text) == ["MAC Address copiado."])
        #expect(feedback.map(\.style) == [.success])
    }

    // MARK: - Back

    @Test func back_shouldNotifyCoordinator() {
        // Given
        var backs = 0
        let sut = DeviceDetailsViewModel(id: "1", service: spy, onBack: { backs += 1 })

        // When
        sut.back()

        // Then
        #expect(backs == 1)
    }
}
