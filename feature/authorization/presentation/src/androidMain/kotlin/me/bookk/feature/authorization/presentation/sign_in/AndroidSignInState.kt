package me.bookk.feature.authorization.presentation.sign_in

import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState

internal class AndroidSignInState : SignInState {
    override val appBar = AndroidAppBarState()
    override val signInButton = AndroidButtonState()
    override val signUpButton = AndroidButtonState()
    override val troubleshootButton = AndroidButtonState()
    override val notification = AndroidNotificationState()
    override val navigation = AndroidNavigationState<SignInNavigationDestination>()
}
