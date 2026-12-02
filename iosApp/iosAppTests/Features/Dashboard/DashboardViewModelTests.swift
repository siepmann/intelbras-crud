import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

@MainActor
struct DashboardViewModelTests {

    // MARK: - Properties

    private let networkError = NSError(
        domain: "test", code: 1, userInfo: ["KotlinException": DeviceError.Network(cause: nil)]
    )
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

    // MARK: - Search and filters

    @Test func updateSearchText_shouldShowTextImmediatelyAndWaitForDebounce() async {
        // Given
        var sleeps: [Duration] = []
        let sut = DashboardViewModel(listing: spy, sleep: { sleeps.append($0) })

        // When
        sut.updateSearchText("sal")

        // Then
        #expect(sut.searchText == "sal")
        #expect(sut.criteria.query == "")

        await sut.debounceTask?.value
        #expect(sut.criteria.query == "sal")
        #expect(sleeps == [.milliseconds(300)])
    }

    @Test func updateSearchText_whenTypingFast_shouldApplyOnlyTheLastText() async {
        // Given
        let sut = DashboardViewModel(listing: spy, sleep: { _ in try Task.checkCancellation() })

        // When
        sut.updateSearchText("s")
        sut.updateSearchText("sa")
        sut.updateSearchText("sala")
        await sut.debounceTask?.value

        // Then
        #expect(sut.criteria.query == "sala")
    }

    @Test func updateSearchText_shouldTrimWhitespace() async {
        // Given
        let sut = DashboardViewModel(listing: spy, sleep: { _ in })

        // When
        sut.updateSearchText("  sala ")
        await sut.debounceTask?.value

        // Then
        #expect(sut.criteria.query == "sala")
    }

    @Test func select_shouldChangeFilterWithoutDebounce() {
        // Given
        let sut = DashboardViewModel(listing: spy)

        // When
        sut.select(filter: .favorites)

        // Then
        #expect(sut.criteria.filter == .favorites)
    }

    @Test func observe_afterSearchAndFilter_shouldQueryWithBothCriteria() async {
        // Given
        let sut = DashboardViewModel(listing: spy, sleep: { _ in })
        sut.updateSearchText("sala")
        await sut.debounceTask?.value
        sut.select(filter: .alarm)

        // When
        await sut.observe()

        // Then
        #expect(spy.observedCriteria == [.init(query: "sala", filter: .alarm)])
    }

    @Test func observe_whenSearchMatchesNothing_shouldShowNoResults() async {
        // Given
        spy.emissionsForCriteria = { query, _ in query.isEmpty ? [[device]] : [[]] }
        let sut = DashboardViewModel(listing: spy, sleep: { _ in })
        await sut.observe()
        sut.updateSearchText("xyz")
        await sut.debounceTask?.value

        // When
        await sut.observe()

        // Then
        #expect(sut.state == .noResults)
    }

    @Test func observe_whenFilterMatchesNothing_shouldShowNoResultsInsteadOfEmpty() async {
        // Given
        spy.emissionsForCriteria = { _, filter in filter == .all ? [[device]] : [[]] }
        let sut = DashboardViewModel(listing: spy)
        await sut.observe()
        sut.select(filter: .favorites)

        // When
        await sut.observe()

        // Then
        #expect(sut.state == .noResults)
    }

    // MARK: - Actions sheet

    @Test func showActions_shouldExposeTargetAndDismissClearsIt() {
        // Given
        let sut = DashboardViewModel(listing: spy)

        // When
        sut.showActions(for: device)

        // Then
        #expect(sut.actionsTarget == device)
        sut.dismissActions()
        #expect(sut.actionsTarget == nil)
    }

    @Test func perform_shouldCloseSheetAndForwardActionWithDevice() {
        // Given
        var received: [(DeviceAction, DeviceRowModel)] = []
        let sut = DashboardViewModel(listing: spy, onAction: { received.append(($0, $1)) })
        sut.showActions(for: device)

        // When
        sut.perform(.edit)

        // Then
        #expect(sut.actionsTarget == nil)
        #expect(received.count == 1)
        #expect(received.first?.0 == .edit)
        #expect(received.first?.1 == device)
    }

    @Test func perform_withoutTarget_shouldDoNothing() {
        // Given
        var count = 0
        let sut = DashboardViewModel(listing: spy, onAction: { _, _ in count += 1 })

        // When
        sut.perform(.edit)

        // Then
        #expect(count == 0)
    }

    // MARK: - Favorites

    @Test func toggleFavorite_whenSaveFails_shouldReportError() async {
        // Given
        spy.favoriteError = networkError
        var feedback: [FeedbackMessage] = []
        let sut = DashboardViewModel(listing: spy, onFeedback: { feedback.append($0) })

        // When
        sut.toggleFavorite(device)
        await sut.favoriteTask?.value

        // Then
        #expect(feedback.map(\.text) == ["Sem conexão com a internet."])
        #expect(feedback.map(\.style) == [.error])
    }

    @Test func toggleFavorite_whenNotFavorite_shouldSaveAsFavorite() async {
        // Given
        let sut = DashboardViewModel(listing: spy)

        // When
        sut.toggleFavorite(device)
        await sut.favoriteTask?.value

        // Then
        #expect(spy.favoriteCalls.map(\.id) == ["1"])
        #expect(spy.favoriteCalls.map(\.isFavorite) == [true])
    }

    @Test func toggleFavorite_whenFavorite_shouldRemoveFromFavorites() async {
        // Given
        let favorite = DeviceRowModel(id: "2", name: "Câmera", subtitle: "SN", kind: .video, isFavorite: true)
        let sut = DashboardViewModel(listing: spy)

        // When
        sut.toggleFavorite(favorite)
        await sut.favoriteTask?.value

        // Then
        #expect(spy.favoriteCalls.map(\.isFavorite) == [false])
    }

    @Test func perform_toggleFavorite_shouldSaveAndNotForwardToCoordinator() async {
        // Given
        var forwarded = 0
        let sut = DashboardViewModel(listing: spy, onAction: { _, _ in forwarded += 1 })
        sut.showActions(for: device)

        // When
        sut.perform(.toggleFavorite)
        await sut.favoriteTask?.value

        // Then
        #expect(spy.favoriteCalls.map(\.id) == ["1"])
        #expect(forwarded == 0)
        #expect(sut.actionsTarget == nil)
    }

    // MARK: - Delete

    @Test func perform_delete_shouldAskConfirmationWithoutDeletingOrForwarding() {
        // Given
        var forwarded = 0
        let sut = DashboardViewModel(listing: spy, onAction: { _, _ in forwarded += 1 })
        sut.showActions(for: device)

        // When
        sut.perform(.delete)

        // Then
        #expect(sut.deleteTarget == device)
        #expect(sut.actionsTarget == nil)
        #expect(spy.deleteCalls.isEmpty)
        #expect(forwarded == 0)
    }

    @Test func cancelDelete_shouldDismissDialogWithoutDeleting() {
        // Given
        let sut = DashboardViewModel(listing: spy)
        sut.showActions(for: device)
        sut.perform(.delete)

        // When
        sut.cancelDelete()

        // Then
        #expect(sut.deleteTarget == nil)
        #expect(spy.deleteCalls.isEmpty)
    }

    @Test func confirmDelete_shouldDeleteByIdAndKindAndDismiss() async {
        // Given
        var feedback: [FeedbackMessage] = []
        let sut = DashboardViewModel(listing: spy, onFeedback: { feedback.append($0) })
        sut.showActions(for: device)
        sut.perform(.delete)

        // When
        sut.confirmDelete()
        await sut.deleteTask?.value

        // Then
        #expect(spy.deleteCalls.map(\.id) == ["1"])
        #expect(spy.deleteCalls.map(\.kind) == [device.kind])
        #expect(sut.deleteTarget == nil)
        #expect(sut.isDeleting == false)
        #expect(feedback.map(\.text) == ["Dispositivo removido."])
        #expect(feedback.map(\.style) == [.success])
    }

    @Test func confirmDelete_whenItFails_shouldKeepDeviceAndReportError() async {
        // Given
        spy.deleteError = networkError
        var feedback: [FeedbackMessage] = []
        let sut = DashboardViewModel(listing: spy, onFeedback: { feedback.append($0) })
        sut.showActions(for: device)
        sut.perform(.delete)

        // When
        sut.confirmDelete()
        await sut.deleteTask?.value

        // Then
        #expect(feedback.map(\.text) == ["Sem conexão com a internet."])
        #expect(feedback.map(\.style) == [.error])
        #expect(sut.deleteTarget == nil)
        #expect(sut.isDeleting == false)
    }

    @Test func confirmDelete_withoutTarget_shouldDoNothing() async {
        // Given
        let sut = DashboardViewModel(listing: spy)

        // When
        sut.confirmDelete()
        await sut.deleteTask?.value

        // Then
        #expect(spy.deleteCalls.isEmpty)
    }

    // MARK: - Add

    @Test func add_shouldNotifyCoordinator() {
        // Given
        var added = 0
        let sut = DashboardViewModel(listing: spy, onAdd: { added += 1 })

        // When
        sut.add()

        // Then
        #expect(added == 1)
    }
}
