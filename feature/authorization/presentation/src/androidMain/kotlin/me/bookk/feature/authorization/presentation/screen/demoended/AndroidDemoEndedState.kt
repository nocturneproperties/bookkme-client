package me.bookk.feature.authorization.presentation.screen.demoended

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState

internal class AndroidDemoEndedState : DemoEndedState {
    override var headline: StringDesc by mutableStateOf("".desc())
    override var message: StringDesc by mutableStateOf("".desc())
    override val keepButton = AndroidButtonState()
    override val logOutButton = AndroidButtonState()
    override val signInButton = AndroidButtonState()
    override val notifications = AndroidNotificationState()
    override val navigation = AndroidNavigationState<DemoEndedDestinations>()
}
