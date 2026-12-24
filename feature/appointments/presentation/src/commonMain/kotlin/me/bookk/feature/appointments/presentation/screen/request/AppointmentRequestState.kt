package me.bookk.feature.appointments.presentation.screen.request

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.designsystem.uistate.ViewState

interface AppointmentRequestState {
    val appBar: AppBarState
    val requests: ListState<AppointmentRequestItemState>
    val refresh: RefreshState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<AppointmentRequestDestinations>

    fun createAppointmentRequestItemState(): AppointmentRequestItemState
}

interface AppointmentRequestItemState : ViewState {
    var isFirst: Boolean
    var isLast: Boolean
    var clientName: String
    var schedule: StringDesc
    var scheduleColor: ColorToken
    var total: StringDesc
    var note: String?
    var services: String
    var blockedTime: BlockedTimePresentation?
    var onClick: () -> Unit
    val approveButton: ButtonState
    val changeTimeButton: ButtonState
    val declineButton: ButtonState
}
