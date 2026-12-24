package me.bookk.feature.authorization.presentation.screen.restoreaccess

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidTextFieldState

internal class AndroidRestoreAccessState : RestoreAccessState {
    override val appBar = AndroidAppBarState()
    override var explanation: StringDesc by mutableStateOf("".desc())
    override val email = AndroidTextFieldState()
    override val notifications = AndroidNotificationState()
    override val navigation = AndroidNavigationState<RestoreAccessDestinations>()
}
