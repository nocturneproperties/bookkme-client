package me.bookk.feature.authorization.presentation.screen.keepdemo

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.TextFieldState

interface KeepDemoState {
    val appBar: AppBarState
    var explanation: StringDesc
    val name: TextFieldState
    val email: TextFieldState
    val confirmButton: ButtonState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<KeepDemoDestinations>
}
