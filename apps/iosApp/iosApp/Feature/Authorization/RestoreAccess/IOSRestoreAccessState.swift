import shared

@Observable
@MainActor
class IOSRestoreAccessState: @MainActor RestoreAccessState, NativeStateRepresentation {
	typealias SwiftType = IOSRestoreAccessState
	typealias KotlinType = RestoreAccessState

	let appBar: any AppBarState
	var explanation: any StringDesc = RawStringDesc(string: "")
	let email: any TextFieldState
	let notifications: any PresentationNotificationState
	let navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		email = IOSTextFieldState()
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
