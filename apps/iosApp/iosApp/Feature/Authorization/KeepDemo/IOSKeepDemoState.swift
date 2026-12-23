import shared

@Observable
@MainActor
class IOSKeepDemoState: @MainActor KeepDemoState, NativeStateRepresentation {
	typealias SwiftType = IOSKeepDemoState
	typealias KotlinType = KeepDemoState

	let appBar: any AppBarState
	var explanation: any StringDesc = RawStringDesc(string: "")
	let name: any TextFieldState
	let email: any TextFieldState
	let confirmButton: any ButtonState
	let notifications: any PresentationNotificationState
	let navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		name = IOSTextFieldState()
		email = IOSTextFieldState()
		confirmButton = IOSButtonState(isEnabled: false)
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
