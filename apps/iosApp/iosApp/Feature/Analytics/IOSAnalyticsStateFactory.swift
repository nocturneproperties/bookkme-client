import shared

@MainActor
class IOSAnalyticsStateFactory: @MainActor AnalyticsStateFactory {
	func createAnalyticsOverviewState() -> any AnalyticsOverviewState {
		return IOSAnalyticsOverviewState()
	}

	func createAnalyticsTeamState() -> any AnalyticsTeamState {
		return IOSAnalyticsTeamState()
	}

	func createAnalyticsEmployeeState() -> any AnalyticsEmployeeState {
		return IOSAnalyticsEmployeeState()
	}

	func createAnalyticsClientsState() -> any AnalyticsClientsState {
		return IOSAnalyticsClientsState()
	}

	func createAnalyticsLostClientsState() -> any AnalyticsLostClientsState {
		return IOSAnalyticsLostClientsState()
	}
}
