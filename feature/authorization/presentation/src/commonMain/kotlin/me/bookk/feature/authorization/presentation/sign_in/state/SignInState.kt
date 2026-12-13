package me.bookk.feature.authorization.presentation.sign_in.state

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.feature.authorization.presentation.sign_in.SignInNavigationDestination

interface SignInState {
    val appBar: AppBarState
    val signInButton: ButtonState
    val signUpButton: ButtonState
    val troubleshootButton: ButtonState
    val notification: PresentationNotificationState
    val navigation: NavigationState<SignInNavigationDestination>
}
