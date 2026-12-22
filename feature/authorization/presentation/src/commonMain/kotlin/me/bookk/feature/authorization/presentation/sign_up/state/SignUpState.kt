package me.bookk.feature.authorization.presentation.sign_up.state

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.feature.authorization.presentation.sign_up.SignUpNavigationDestination

interface SignUpState : LegalAcceptanceState {
    val appBar: AppBarState
    val name: TextFieldState
    val email: TextFieldState
    val whyNoPasswordButton: ButtonState
    val confirmButton: ButtonState
    val notification: PresentationNotificationState
    val navigation: NavigationState<SignUpNavigationDestination>
}
