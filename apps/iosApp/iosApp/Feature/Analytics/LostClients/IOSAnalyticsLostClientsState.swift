import shared
import SwiftUI

@Observable
@MainActor
class IOSAnalyticsLostClientsState: @MainActor AnalyticsLostClientsState, NativeStateRepresentation {

	typealias SwiftType = IOSAnalyticsLostClientsState
	typealias KotlinType = AnalyticsLostClientsState

	let appBar: any AppBarState
	let refresh: any RefreshState
	let clients: any ListState
	let navigation: any NavigationState
	let notifications: any PresentationNotificationState

	init() {
		appBar = IOSAppBarState()
		refresh = IOSRefreshState()
		clients = IOSListState<UIAnalyticsClientRow>()
		navigation = IOSNavigationState()
		notifications = IOSNotificationState()
	}
}
