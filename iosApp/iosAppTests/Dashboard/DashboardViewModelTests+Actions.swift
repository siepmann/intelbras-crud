import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

@MainActor
extension DashboardViewModelTests {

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
        #expect(sut.criteria.filter == .favorites)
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
        #expect(sut.criteria.filter == .all)
    }

    @Test func toggleFavorite_whenSaveFails_shouldKeepCurrentFilter() async {
        // Given
        spy.favoriteError = networkError
        let sut = DashboardViewModel(listing: spy)
        sut.select(filter: .video)

        // When
        sut.toggleFavorite(device)
        await sut.favoriteTask?.value

        // Then
        #expect(sut.criteria.filter == .video)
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
}
