import shared
import SwiftUI

@Observable
@MainActor
class IOSAnalyticsOverviewState: @MainActor AnalyticsOverviewState, NativeStateRepresentation {

	typealias SwiftType = IOSAnalyticsOverviewState
	typealias KotlinType = AnalyticsOverviewState

	let appBar: any AppBarState
	let period: any AnalyticsPeriodState
	let refresh: any RefreshState
	let sections: any ListState
	let navigation: any NavigationState
	let notifications: any PresentationNotificationState

	init() {
		appBar = IOSAppBarState()
		period = IOSAnalyticsPeriodState()
		refresh = IOSRefreshState()
		sections = IOSListState<UIAnalyticsSection>()
		navigation = IOSNavigationState()
		notifications = IOSNotificationState()
	}
}
