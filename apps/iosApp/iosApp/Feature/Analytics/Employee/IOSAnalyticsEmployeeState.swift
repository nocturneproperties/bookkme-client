import shared
import SwiftUI

@Observable
@MainActor
class IOSAnalyticsEmployeeState: @MainActor AnalyticsEmployeeState, NativeStateRepresentation {

	typealias SwiftType = IOSAnalyticsEmployeeState
	typealias KotlinType = AnalyticsEmployeeState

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
