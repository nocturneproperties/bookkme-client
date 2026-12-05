package me.bookk.feature.clients.presentation.create

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.TextFieldState

interface CreateClientState {
    val appBar: AppBarState
    val name: TextFieldState
    val lastName: TextFieldState
    val phone: TextFieldState
    val email: TextFieldState
    var contactFooter: StringDesc
    val telegram: TextFieldState

    val submit: ButtonState

    val notifications: PresentationNotificationState
    val navigation: NavigationState<CreateClientDestination>
}
