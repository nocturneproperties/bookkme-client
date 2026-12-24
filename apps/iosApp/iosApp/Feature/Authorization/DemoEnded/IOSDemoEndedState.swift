import shared

@Observable
@MainActor
class IOSDemoEndedState: @MainActor DemoEndedState, NativeStateRepresentation {
	typealias SwiftType = IOSDemoEndedState
	typealias KotlinType = DemoEndedState

	var headline: any StringDesc = RawStringDesc(string: "")
	var message: any StringDesc = RawStringDesc(string: "")
	let keepButton: any ButtonState
	let logOutButton: any ButtonState
	let signInButton: any ButtonState
	let notifications: any PresentationNotificationState
	let navigation: any NavigationState

	init() {
		keepButton = IOSButtonState()
		logOutButton = IOSButtonState()
		signInButton = IOSButtonState()
		notifications = IOSNotificationState()
		navigation = IOSNavigationState()
	}
}
