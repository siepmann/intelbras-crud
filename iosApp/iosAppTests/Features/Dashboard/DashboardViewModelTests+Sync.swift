import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

@MainActor
extension DashboardViewModelTests {

    // MARK: - Offline sync

    @Test func observeSyncSummary_shouldExposeLatestSummary() async {
        // Given
        spy.summaries = [SyncSummaryModel(pending: 1, failed: 0), SyncSummaryModel(pending: 2, failed: 1)]
        let sut = DashboardViewModel(listing: spy)

        // When
        await sut.observeSyncSummary()

        // Then
        #expect(sut.syncSummary == SyncSummaryModel(pending: 2, failed: 1))
    }

    @Test func observeTotalCount_shouldExposeLatestTotalRegardlessOfFilter() async {
        // Given
        spy.totals = [3, 4]
        spy.emissions = [[device]]
        let sut = DashboardViewModel(listing: spy)
        sut.select(filter: .favorites)

        // When
        await sut.observe()
        await sut.observeTotalCount()

        // Then
        #expect(sut.totalCount == 4)
    }

    @Test func perform_retrySync_shouldRetryDeviceAndNotForward() async {
        // Given
        var forwarded = 0
        let sut = DashboardViewModel(listing: spy, onAction: { _, _ in forwarded += 1 })
        sut.showActions(for: device)

        // When
        sut.perform(.retrySync)
        await sut.syncTask?.value

        // Then
        #expect(spy.retryCalls == ["1"])
        #expect(sut.actionsTarget == nil)
        #expect(forwarded == 0)
    }

    @Test func perform_discardChanges_shouldDiscardDevice() async {
        // Given
        let sut = DashboardViewModel(listing: spy)
        sut.showActions(for: device)

        // When
        sut.perform(.discardChanges)
        await sut.syncTask?.value

        // Then
        #expect(spy.discardCalls == ["1"])
    }

    @Test func confirmDelete_whenQueued_shouldWarnItWillBeSentLater() async {
        // Given
        spy.deleteResult = .queued
        var feedback: [FeedbackMessage] = []
        let sut = DashboardViewModel(listing: spy, onFeedback: { feedback.append($0) })
        sut.showActions(for: device)
        sut.perform(.delete)

        // When
        sut.confirmDelete()
        await sut.deleteTask?.value

        // Then
        #expect(feedback.map(\.text) == ["Removido offline. Será enviado quando houver conexão."])
        #expect(feedback.map(\.style) == [.success])
    }

    @Test func availableActions_forFailedDevice_shouldOfferRetryAndDiscard() {
        // Given
        let failed = DeviceRowModel(
            id: "1", name: "Central", subtitle: "AA", kind: .alarm, isFavorite: false, syncState: .failed
        )

        // When / Then
        #expect(
            DeviceAction.available(for: failed)
                == [.info, .edit, .retrySync, .discardChanges, .toggleFavorite, .delete]
        )
        #expect(DeviceAction.available(for: device) == [.info, .edit, .toggleFavorite, .delete])
    }
}
