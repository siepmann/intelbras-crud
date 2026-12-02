import Foundation
import Testing

@testable import IntelbrasDevices

@MainActor
struct AppCoordinatorTests {

    // MARK: - Properties

    let formSpy = DeviceFormServiceSpy()
    let device = DeviceRowModel(
        id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: false
    )

    // MARK: - Dashboard navigation

    @Test func dashboardAdd_shouldPushAddDeviceRoute() {
        // Given
        let sut = makeSut()

        // When
        sut.dashboardViewModel.add()

        // Then
        #expect(sut.path == [.addDevice])
    }

    @Test func dashboardEditAction_shouldPushEditRouteWithDeviceId() {
        // Given
        let sut = makeSut()
        sut.dashboardViewModel.showActions(for: device)

        // When
        sut.dashboardViewModel.perform(.edit)

        // Then
        #expect(sut.path == [.editDevice(id: "1")])
    }

    @Test func dashboardInfoAction_shouldPushDetailsRouteWithDeviceId() {
        // Given
        let sut = makeSut()
        sut.dashboardViewModel.showActions(for: device)

        // When
        sut.dashboardViewModel.perform(.info)

        // Then
        #expect(sut.path == [.details(id: "1")])
    }

    @Test func dashboardActionsHandledByDashboard_shouldNotNavigate() {
        // Given
        let sut = makeSut()

        // When
        for action in [DeviceAction.delete, .retrySync, .discardChanges] {
            sut.dashboardViewModel.showActions(for: device)
            sut.dashboardViewModel.perform(action)
        }

        // Then
        #expect(sut.path.isEmpty)
    }

    // MARK: - Form

    @Test func formCancel_shouldPopRoute() {
        // Given
        let sut = makeSut()
        sut.path = [.addDevice]

        // When
        sut.makeDeviceFormViewModel().cancel()

        // Then
        #expect(sut.path.isEmpty)
    }

    @Test func formSubmit_shouldPopRouteAndShowFeedback() async {
        // Given
        let sut = makeSut()
        sut.path = [.addDevice]
        let form = sut.makeDeviceFormViewModel()
        form.input.name = "Central Sala"

        // When
        await form.submit()

        // Then
        #expect(sut.path.isEmpty)
        #expect(sut.feedback.current?.text == "Dispositivo adicionado.")
    }

    @Test func formInEditMode_shouldTitleAsEdit() {
        // Given / When
        let form = makeSut().makeDeviceFormViewModel(mode: .edit(id: "1"))

        // Then
        #expect(form.title == "Editar dispositivo")
    }

    // MARK: - Details

    @Test func detailsBack_shouldPopRoute() {
        // Given
        let sut = makeSut()
        sut.path = [.details(id: "1")]

        // When
        sut.makeDeviceDetailsViewModel(id: "1").back()

        // Then
        #expect(sut.path.isEmpty)
    }

    @Test func detailsCopy_shouldShowFeedback() {
        // Given
        let sut = makeSut()
        let row = DeviceDetailRow(label: "MAC Address", value: "AA:BB", isCopyable: true)

        // When
        sut.makeDeviceDetailsViewModel(id: "1").copyValue(of: row)

        // Then
        #expect(sut.feedback.current?.text == "MAC Address copiado.")
    }

    // MARK: - Helpers

    private func makeSut() -> AppCoordinator {
        AppCoordinator(
            listing: DeviceListingSpy(),
            formService: { formSpy },
            detailsService: { DeviceDetailsServiceSpy() }
        )
    }
}
