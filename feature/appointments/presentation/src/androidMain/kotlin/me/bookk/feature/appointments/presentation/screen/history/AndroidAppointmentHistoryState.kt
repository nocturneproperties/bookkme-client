package me.bookk.feature.appointments.presentation.screen.history

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidDateRangePickerState
import me.bookk.designsystem.uistate.AndroidFilterChipState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.AndroidMultiSelectPickerState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidRefreshState
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.DateRangePickerState
import me.bookk.designsystem.uistate.FilterChipState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.MultiSelectPickerState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import kotlin.uuid.Uuid

internal class AndroidAppointmentHistoryState : AppointmentHistoryState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val searchField: TextFieldState = AndroidTextFieldState()
    override val statusFilter: StatusFilterState = AndroidStatusFilterState()
    override val periodFilter: PeriodFilterState = AndroidPeriodFilterState()
    override val clientFilter: ClientFilterState = AndroidClientFilterState()
    override val employeeFilter: EmployeeFilterState = AndroidEmployeeFilterState()
    override val appointments: ListState<AppointmentHistoryItemState> = AndroidListState()
    override val refresh: RefreshState = AndroidRefreshState()
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<AppointmentHistoryDestinations> =
        AndroidNavigationState()
}

internal class AndroidStatusFilterState : StatusFilterState {
    override val chip: FilterChipState = AndroidFilterChipState()
    override val picker: MultiSelectPickerState<SimplePickerPresentation<AppointmentStatus>> =
        AndroidMultiSelectPickerState()
}

internal class AndroidPeriodFilterState : PeriodFilterState {
    override val chip: FilterChipState = AndroidFilterChipState()
    override val picker: SingleSelectFieldState<SimplePickerPresentation<HistoryPeriod>> =
        AndroidSingleSelectFieldState()
    override val customRange: DateRangePickerState = AndroidDateRangePickerState()
}

internal class AndroidClientFilterState : ClientFilterState {
    override val chip: FilterChipState = AndroidFilterChipState()
    override var isPickerVisible: Boolean by mutableStateOf(false)
    override var onClientPicked: (Uuid) -> Unit = {}
}

internal class AndroidEmployeeFilterState : EmployeeFilterState {
    override val chip: FilterChipState = AndroidFilterChipState()
    override val picker: SingleSelectFieldState<SimplePickerPresentation<EmployeeSnapshot?>> =
        AndroidSingleSelectFieldState()
}
