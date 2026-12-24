package me.bookk.feature.authorization.presentation.troubleshoot

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootReason
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootState

internal class AndroidTroubleshootState : TroubleshootState {
    override val appBar: AppBarState = AndroidAppBarState()
    override var subtitle: StringDesc by mutableStateOf("".desc())
    override var reasons: List<TroubleshootReason> by mutableStateOf(emptyList())
    override val contactSupportButton: ButtonState = AndroidButtonState()
    override val restoreAccessButton: ButtonState = AndroidButtonState()
    override val navigation: NavigationState<TroubleshootNavigationDestination> =
        AndroidNavigationState()
}
