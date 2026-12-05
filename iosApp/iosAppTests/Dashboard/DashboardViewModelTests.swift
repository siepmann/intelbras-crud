import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

@MainActor
struct DashboardViewModelTests {

    // MARK: - Properties

    let networkError = NSError(
        domain: "test", code: 1, userInfo: ["KotlinException": DeviceError.Network(cause: nil)]
    )
    let spy = DeviceListingSpy()
    let device = DeviceRowModel(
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
        await sut.observe()
        await sut.refresh()

        // Then
        #expect(sut.state == .content([device], syncError: nil))
        #expect(spy.refreshCallCount == 1)
    }

    @Test func start_withNoDevices_shouldShowEmpty() async {
        // Given
        spy.emissions = [[]]
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.observe()
        await sut.refresh()

        // Then
        #expect(sut.state == .empty)
    }

    @Test func start_whenRefreshFailsWithoutDevices_shouldShowError() async {
        // Given
        spy.emissions = [[]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.observe()
        await sut.refresh()

        // Then
        #expect(sut.state == .error("Sem conexão com a internet."))
    }

    @Test func start_whenRefreshFailsWithStoredDevices_shouldKeepContent() async {
        // Given
        spy.emissions = [[device]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.observe()
        await sut.refresh()

        // Then
        #expect(sut.state == .content([device], syncError: "Sem conexão com a internet."))
    }

    @Test func refresh_afterError_shouldRecover() async {
        // Given
        spy.emissions = [[]]
        spy.refreshError = NSError(domain: "test", code: 1, userInfo: [NSLocalizedDescriptionKey: "Falha"])
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.refresh()

        // When
        spy.refreshError = nil
        await sut.refresh()

        // Then
        #expect(sut.state == .empty)
        #expect(spy.refreshCallCount == 2)
    }

    @Test func refresh_whileSyncing_shouldIgnoreRepeatedCalls() async {
        // Given
        let sut = DashboardViewModel(listing: spy)
        var continuation: CheckedContinuation<Void, Never>?
        let (started, startedSignal) = AsyncStream.makeStream(of: Void.self)
        spy.refreshHandler = {
            await withCheckedContinuation {
                continuation = $0
                startedSignal.yield()
            }
        }

        // When
        let first = Task { await sut.refresh() }
        for await _ in started { break }
        await sut.refresh()
        continuation?.resume()
        await first.value

        // Then
        #expect(spy.refreshCallCount == 1)
    }
}
