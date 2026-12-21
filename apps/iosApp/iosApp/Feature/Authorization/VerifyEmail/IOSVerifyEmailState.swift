import shared
import SwiftUI

@MainActor
@Observable
class IOSVerifyEmailState: @MainActor VerifyEmailState, NativeStateRepresentation {
    typealias SwiftType = IOSVerifyEmailState
    typealias KotlinType = VerifyEmailState

    let appBar: any AppBarState
    var codeSentMessage: any StringDesc = RawStringDesc(string: "")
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
