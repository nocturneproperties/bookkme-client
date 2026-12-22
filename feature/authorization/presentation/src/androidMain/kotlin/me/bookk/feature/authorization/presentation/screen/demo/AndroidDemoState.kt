package me.bookk.feature.authorization.presentation.screen.demo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentsState

internal class AndroidDemoState : DemoState {
    override val appBar = AndroidAppBarState()
    override val businessKind: SingleSelectFieldState<DemoBusinessKindOption> =
        AndroidSingleSelectFieldState()
    override val legalAcceptance = AndroidBooleanState()
    override var legalDocuments: SignUpLegalDocumentsState? by mutableStateOf(null)
    override val reloadLegalDocuments = AndroidButtonState()
    override val startButton = AndroidButtonState(isEnabled = false)
    override val notifications = AndroidNotificationState()
    override val navigation = AndroidNavigationState<DemoDestinations>()
}
