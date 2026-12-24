import shared

@Observable
@MainActor
class IOSRestoreAccessCodeState: @MainActor RestoreAccessCodeState, NativeStateRepresentation {
	typealias SwiftType = IOSRestoreAccessCodeState
	typealias KotlinType = RestoreAccessCodeState

	let appBar: any AppBarState
	var explanation: any StringDesc = RawStringDesc(string: "")
	let code: any TextFieldState
	let resendButton: any ButtonState
	let notifications: any PresentationNotificationState
	let navigation: any NavigationState

	init() {
		appBar = IOSAppBarState()
		code = IOSTextFieldState()
		resendButton = IOSButtonState(isEnabled: false)
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
