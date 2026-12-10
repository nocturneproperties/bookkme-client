import shared

@MainActor
class IOSAnalyticsStateFactory: @MainActor AnalyticsStateFactory {
	func createAnalyticsOverviewState() -> any AnalyticsOverviewState {
		return IOSAnalyticsOverviewState()
	}
}
