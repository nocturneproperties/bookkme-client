import SwiftUI
import shared

@Observable
@MainActor
class IOSSelectServicesState: @MainActor SelectServicesState, NativeStateRepresentation {
	typealias SwiftType = IOSSelectServicesState
	typealias KotlinType = SelectServicesState

	let appBar: any AppBarState
	let searchField: any TextFieldState
	let refreshState: any RefreshState
	let sections: any ListState
	let navigation: any NavigationState
	let notifications: any PresentationNotificationState

	init() {
		appBar = IOSAppBarState()
		searchField = IOSTextFieldState()
		refreshState = IOSRefreshState()
		sections = IOSListState<SelectServicesSection>()
		navigation = IOSNavigationState()
		notifications = IOSNotificationState()
	}
}

extension SelectServicesSection: @retroactive Identifiable {}
