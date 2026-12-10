import shared
import SwiftUI

@Observable
@MainActor
class IOSAnalyticsOverviewState: @MainActor AnalyticsOverviewState, NativeStateRepresentation {

	typealias SwiftType = IOSAnalyticsOverviewState
	typealias KotlinType = AnalyticsOverviewState

	let appBar: any AppBarState
	let period: any AnalyticsPeriodState
	var title: any StringDesc
	var message: any StringDesc
	let navigation: any NavigationState
	let notifications: any PresentationNotificationState

	init() {
		appBar = IOSAppBarState()
		period = IOSAnalyticsPeriodState()
		title = RawStringDesc(string: "")
		message = RawStringDesc(string: "")
		navigation = IOSNavigationState()
		notifications = IOSNotificationState()
	}
}
