import SharedLogic
import Testing

@testable import IntelbrasDevices

/// O estado "durante o refresh" é capturado dentro do próprio spy: sem esperas por tempo.
@MainActor
extension DashboardViewModelTests {

    private var staleMessage: String { "Sem conexão com a internet." }

    // MARK: - Appearance

    @Test func onAppear_firstTime_shouldRefreshShowingLoading() async {
        // Given
        spy.emissions = [[]]
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        var stateWhileRefreshing: DashboardViewModel.State?
        spy.refreshHandler = { @MainActor in stateWhileRefreshing = sut.state }

        // When
        await sut.onAppear()

        // Then
        #expect(spy.refreshCallCount == 1)
        #expect(stateWhileRefreshing == .loading)
        #expect(sut.state == .empty)
    }

    @Test func onAppear_onReturn_shouldKeepStaleMessageUntilRefreshSucceeds() async {
        // Given
        spy.emissions = [[device]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.onAppear()
        spy.refreshError = nil
        var stateWhileRefreshing: DashboardViewModel.State?
        spy.refreshHandler = { @MainActor in stateWhileRefreshing = sut.state }

        // When
        await sut.onAppear()

        // Then
        #expect(spy.refreshCallCount == 2)
        #expect(stateWhileRefreshing == .content([device], syncError: staleMessage))
        #expect(sut.state == .content([device], syncError: nil))
    }

    @Test func onAppear_onReturnWithEmptyList_shouldNotShowLoading() async {
        // Given
        spy.emissions = [[]]
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.onAppear()
        var stateWhileRefreshing: DashboardViewModel.State?
        spy.refreshHandler = { @MainActor in stateWhileRefreshing = sut.state }

        // When
        await sut.onAppear()

        // Then
        #expect(spy.refreshCallCount == 2)
        #expect(stateWhileRefreshing == .empty)
    }

    // MARK: - Silent refresh

    @Test func silentRefresh_withoutDevicesAfterError_shouldKeepErrorInsteadOfLoading() async {
        // Given
        spy.emissions = [[]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.refresh()
        spy.refreshError = nil
        var stateWhileRefreshing: DashboardViewModel.State?
        spy.refreshHandler = { @MainActor in stateWhileRefreshing = sut.state }

        // When
        await sut.refresh(isSilent: true)

        // Then
        #expect(stateWhileRefreshing == .error(staleMessage))
        #expect(sut.state == .empty)
    }

    @Test func silentRefresh_whenCancelled_shouldKeepStaleMessage() async {
        // Given
        spy.emissions = [[device]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.refresh()
        spy.refreshError = nil
        spy.refreshHandler = {
            withUnsafeCurrentTask { $0?.cancel() }
            throw CancellationError()
        }

        // When
        await Task { await sut.refresh(isSilent: true) }.value

        // Then
        #expect(spy.refreshCallCount == 2)
        #expect(sut.state == .content([device], syncError: staleMessage))
    }

    @Test func refresh_notSilentWithoutDevicesAfterError_shouldShowLoading() async {
        // Given
        spy.emissions = [[]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.refresh()
        spy.refreshError = nil
        var stateWhileRefreshing: DashboardViewModel.State?
        spy.refreshHandler = { @MainActor in stateWhileRefreshing = sut.state }

        // When
        await sut.refresh()

        // Then
        #expect(stateWhileRefreshing == .loading)
    }

    // MARK: - Reconnection

    @Test func onReconnection_shouldRemoveStaleDataMessage() async {
        // Given
        spy.emissions = [[device]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.refresh()
        spy.refreshError = nil
        spy.reconnections = Self.singleReconnection()

        // When
        await sut.observeReconnections()

        // Then
        #expect(spy.refreshCallCount == 2)
        #expect(sut.state == .content([device], syncError: nil))
    }

    @Test func onReconnection_whenRefreshFails_shouldKeepStaleDataMessageThroughout() async {
        // Given
        spy.emissions = [[device]]
        spy.refreshError = networkError
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        await sut.refresh()
        var stateWhileRefreshing: DashboardViewModel.State?
        spy.refreshHandler = { @MainActor in stateWhileRefreshing = sut.state }
        spy.reconnections = Self.singleReconnection()

        // When
        await sut.observeReconnections()

        // Then
        let stale = DashboardViewModel.State.content([device], syncError: staleMessage)
        #expect(spy.refreshCallCount == 2)
        #expect(stateWhileRefreshing == stale)
        #expect(sut.state == stale)
    }

    @Test func reconnection_duringRefresh_shouldRefreshAgainAfterIt() async {
        // Given
        spy.emissions = [[device]]
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        let offline = networkError
        var callsWhileRunning = 0
        spy.refreshHandler = { @MainActor [spy] in
            guard spy.refreshCallCount == 1 else { return }
            // A conexão volta enquanto o primeiro refresh ainda está em andamento.
            spy.reconnections = Self.singleReconnection()
            await sut.observeReconnections()
            callsWhileRunning = spy.refreshCallCount
            throw offline
        }

        // When
        await sut.refresh()

        // Then
        #expect(callsWhileRunning == 1)
        #expect(spy.refreshCallCount == 2)
        #expect(sut.state == .content([device], syncError: nil))
    }

    // MARK: - Helpers

    private static func singleReconnection() -> AsyncStream<Void> {
        AsyncStream { continuation in
            continuation.yield()
            continuation.finish()
        }
    }
}
