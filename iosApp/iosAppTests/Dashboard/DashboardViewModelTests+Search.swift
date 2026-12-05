import Foundation
import SharedLogic
import Testing

@testable import IntelbrasDevices

@MainActor
extension DashboardViewModelTests {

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
}
