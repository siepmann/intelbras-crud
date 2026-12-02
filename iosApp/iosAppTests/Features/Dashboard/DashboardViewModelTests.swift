import Foundation
import Testing

@testable import IntelbrasDevices

@MainActor
struct DashboardViewModelTests {

    // MARK: - Properties

    private let spy = DeviceListingSpy()
    private let device = DeviceRowModel(
        id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: false
    )

    // MARK: - Tests

    @Test func initialState_shouldBeLoading() {
        // Given / When
        let sut = DashboardViewModel(listing: spy)

        // Then
        #expect(sut.state == .loading)
    }

    @Test func start_withStoredDevices_shouldShowContent() async {
        // Given
        spy.emissions = [[device]]
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.start()

        // Then
        #expect(sut.state == .content([device], syncError: nil))
        #expect(spy.refreshCallCount == 1)
    }

    @Test func start_withNoDevices_shouldShowEmpty() async {
        // Given
        spy.emissions = [[]]
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.start()

        // Then
        #expect(sut.state == .empty)
    }

    @Test func start_whenRefreshFailsWithoutDevices_shouldShowError() async {
        // Given
        spy.emissions = [[]]
        spy.refreshError = NSError(domain: "test", code: 1, userInfo: [NSLocalizedDescriptionKey: "Sem conexão"])
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.start()

        // Then
        #expect(sut.state == .error("Sem conexão"))
    }

    @Test func start_whenRefreshFailsWithStoredDevices_shouldKeepContent() async {
        // Given
        spy.emissions = [[device]]
        spy.refreshError = NSError(domain: "test", code: 1, userInfo: [NSLocalizedDescriptionKey: "Sem conexão"])
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.start()

        // Then
        #expect(sut.state == .content([device], syncError: "Sem conexão"))
    }

    @Test func refresh_afterError_shouldRecover() async {
        // Given
        spy.emissions = [[]]
        spy.refreshError = NSError(domain: "test", code: 1, userInfo: [NSLocalizedDescriptionKey: "Falha"])
        let sut = DashboardViewModel(listing: spy)
        await sut.start()

        // When
        spy.refreshError = nil
        await sut.refresh()

        // Then
        #expect(sut.state == .empty)
        #expect(spy.refreshCallCount == 2)
    }
}
