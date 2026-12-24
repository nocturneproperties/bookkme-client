package me.bookk.feature.appointments.presentation.screen.request

import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidRefreshState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState

internal class AndroidAppointmentRequestState : AppointmentRequestState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val requests: ListState<AppointmentRequestItemState> = AndroidListState()
    override val refresh: RefreshState = AndroidRefreshState()
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<AppointmentRequestDestinations> =
        AndroidNavigationState()

    override fun createAppointmentRequestItemState(): AppointmentRequestItemState {
        return AndroidAppointmentRequestItemState()
    }
}
