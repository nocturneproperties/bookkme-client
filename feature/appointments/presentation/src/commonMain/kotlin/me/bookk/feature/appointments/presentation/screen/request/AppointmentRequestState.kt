package me.bookk.feature.appointments.presentation.screen.request

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.ViewState

interface AppointmentRequestState {
    val appBar: AppBarState
    val requests: ListState<AppointmentRequestItemState>
    val notifications: PresentationNotificationState
    val navigation: NavigationState<AppointmentRequestDestinations>

    fun createAppointmentRequestItemState(): AppointmentRequestItemState
}

interface AppointmentRequestItemState : ViewState {
    var clientName: String
    var clientInitials: String
    var schedule: StringDesc
    var reference: String?
    var services: List<StringDesc>
    var price: String
    var note: String
    var onClick: () -> Unit
    var onCallClick: (() -> Unit)?
    val approveButton: ButtonState
    val declineButton: ButtonState
}
