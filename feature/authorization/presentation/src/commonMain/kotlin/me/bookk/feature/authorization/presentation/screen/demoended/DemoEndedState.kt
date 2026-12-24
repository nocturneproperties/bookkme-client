package me.bookk.feature.authorization.presentation.screen.demoended

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState

interface DemoEndedState {
    var headline: StringDesc
    var message: StringDesc
    val keepButton: ButtonState
    val logOutButton: ButtonState
    val signInButton: ButtonState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<DemoEndedDestinations>
}
