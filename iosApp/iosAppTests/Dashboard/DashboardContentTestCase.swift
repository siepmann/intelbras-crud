import SwiftUI
import XCTest

@testable import IntelbrasDevices

final class DashboardContentTestCase: XCTestCase {

    // MARK: - Properties

    private let size = CGSize(width: 393, height: 600)

    // MARK: - Snapshots

    func test_view_withLoading_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(state: .loading)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withDevices_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(state: .content([
            DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: true),
            DeviceRowModel(id: "2", name: "Câmera Garagem", subtitle: "SN-998", kind: .video, isFavorite: false)
        ], syncError: nil), totalCount: 2)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withPendingAndFailedDevices_shouldShowBadgesAndCounters() {
        // Given / When
        let sut = makeSut(
            state: .content([
                DeviceRowModel(
                    id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: true,
                    syncState: .pending
                ),
                DeviceRowModel(
                    id: "2", name: "Câmera Garagem", subtitle: "SN-998", kind: .video, isFavorite: false,
                    syncState: .failed
                ),
                DeviceRowModel(id: "3", name: "Câmera Quintal", subtitle: "SN-777", kind: .video, isFavorite: false)
            ], syncError: nil),
            totalCount: 3,
            syncSummary: SyncSummaryModel(pending: 1, failed: 1)
        )

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withDevicesAndSyncError_shouldShowNoticeAndMatchSnapshot() {
        // Given / When
        let sut = makeSut(state: .content([
            DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: true)
        ], syncError: "Sem conexão."), totalCount: 1)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withSearchAndFilter_shouldShowFilledSearchAndSelectedChip() {
        // Given / When
        let sut = makeSut(
            state: .content([
                DeviceRowModel(id: "1", name: "Central Sala", subtitle: "AABBCCDDEEFF", kind: .alarm, isFavorite: true)
            ], syncError: nil),
            totalCount: 3,
            searchText: "sala",
            filter: .alarm
        )

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withNoResults_shouldKeepSearchAndShowMessage() {
        // Given / When
        let sut = makeSut(state: .noResults, totalCount: 3, searchText: "xyz", filter: .favorites)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withEmpty_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(state: .empty)

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    func test_view_withError_shouldMatchSnapshot() {
        // Given / When
        let sut = makeSut(state: .error("Sem conexão com o servidor"))

        // Then
        assertSnapshot(matching: sut, size: size)
    }

    // MARK: - Helpers

    private func makeSut(
        state: DashboardViewModel.State,
        totalCount: Int = 0,
        syncSummary: SyncSummaryModel = .none,
        searchText: String = "",
        filter: DeviceFilterOption = .all
    ) -> some View {
        DashboardContent(
            state: state,
            totalCount: totalCount,
            syncSummary: syncSummary,
            searchText: .constant(searchText),
            filter: .constant(filter),
            onMore: { _ in },
            onRefresh: {},
            onRetry: {},
            onAdd: {}
        )
    }
}
