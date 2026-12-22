package me.bookk.feature.authorization.presentation.sign_in.state

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.feature.authorization.presentation.sign_in.SignInNavigationDestination

interface SignInState {
    var demoHeadline: StringDesc
    val demoButton: ButtonState
    var demoLength: StringDesc
    var demoDescription: StringDesc
    val signInButton: ButtonState
    val signUpButton: ButtonState
    val troubleshootButton: ButtonState
    val notification: PresentationNotificationState
    val navigation: NavigationState<SignInNavigationDestination>
}
