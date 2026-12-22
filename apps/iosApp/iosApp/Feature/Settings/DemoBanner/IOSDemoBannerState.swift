import shared

@MainActor
@Observable
class IOSDemoBannerState: @MainActor DemoBannerState {
	var isVisible = false
	var icon: (any ImageDesc)?
	var message: any StringDesc = RawStringDesc(string: "")
	let keepButton: any ButtonState = IOSButtonState()
	let navigation: any NavigationState = IOSNavigationState()
}
