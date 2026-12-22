package me.bookk.feature.authorization.presentation.screen.demo

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.presentation.sign_up.state.LegalAcceptanceState

typealias DemoBusinessKindOption = SimplePickerPresentation<DemoBusinessKind>

interface DemoState : LegalAcceptanceState {
    val appBar: AppBarState
    val businessKind: SingleSelectFieldState<DemoBusinessKindOption>
    val startButton: ButtonState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<DemoDestinations>
}
