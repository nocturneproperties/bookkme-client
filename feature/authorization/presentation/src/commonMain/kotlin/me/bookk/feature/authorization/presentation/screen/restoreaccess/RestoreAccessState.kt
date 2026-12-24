package me.bookk.feature.authorization.presentation.screen.restoreaccess

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.TextFieldState

interface RestoreAccessState {
    val appBar: AppBarState
    var explanation: StringDesc
    val email: TextFieldState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<RestoreAccessDestinations>
}
