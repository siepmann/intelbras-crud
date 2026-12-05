import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

@MainActor
extension DashboardViewModelTests {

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
