package me.bookk.feature.authorization.presentation.sign_in

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.feature.authorization.presentation.sign_in.state.SignInState

internal class AndroidSignInState : SignInState {
    override var demoHeadline: StringDesc by mutableStateOf("".desc())
    override val demoButton = AndroidButtonState()
    override var demoLength: StringDesc by mutableStateOf("".desc())
    override var demoDescription: StringDesc by mutableStateOf("".desc())
    override val signInButton = AndroidButtonState()
    override val signUpButton = AndroidButtonState()
    override val troubleshootButton = AndroidButtonState()
    override val notification = AndroidNotificationState()
    override val navigation = AndroidNavigationState<SignInNavigationDestination>()
}
