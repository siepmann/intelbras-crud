import SwiftUI
import XCTest

@testable import IntelbrasDevices

@MainActor
final class DeviceDetailsViewTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 400)
    private let spy = DeviceDetailsServiceSpy()

    // MARK: - Snapshots

    func test_view_withAlarm_shouldShowTypeAndMac() async {
        // Given
        spy.emissions = [DeviceDetailsModel(
            name: "Central de alarme",
            kind: .alarm,
            rows: [
                DeviceDetailRow(label: "Tipo", value: "Alarme"),
                DeviceDetailRow(label: "MAC Address", value: "A0:B1:C2:D3:E4:F5", isCopyable: true)
            ]
        )]

        // When / Then
        assertSnapshot(matching: await makeSUT(), size: size)
    }

    func test_view_withVideo_shouldShowSerialAndUser() async {
        // Given
        spy.emissions = [DeviceDetailsModel(
            name: "Câmera 1",
            kind: .video,
            rows: [
                DeviceDetailRow(label: "Tipo", value: "Vídeo"),
                DeviceDetailRow(label: "Número de série", value: "ABCDE123456789", isCopyable: true),
                DeviceDetailRow(label: "Usuário", value: "admin")
            ]
        )]

        // When / Then
        assertSnapshot(matching: await makeSUT(), size: size)
    }

    func test_view_whileLoading_shouldShowProgress() {
        // Given
        let viewModel = DeviceDetailsViewModel(id: "1", service: spy)

        // When / Then
        assertSnapshot(matching: DeviceDetailsView(viewModel: viewModel), size: size)
    }

    func test_view_whenDeviceIsMissing_shouldShowNotFound() async {
        // Given
        spy.emissions = [nil]

        // When / Then
        assertSnapshot(matching: await makeSUT(), size: size)
    }

    // MARK: - Helpers

    private func makeSUT() async -> DeviceDetailsView {
        let viewModel = DeviceDetailsViewModel(id: "1", service: spy)
        await viewModel.observe()
        return DeviceDetailsView(viewModel: viewModel)
    }
}
