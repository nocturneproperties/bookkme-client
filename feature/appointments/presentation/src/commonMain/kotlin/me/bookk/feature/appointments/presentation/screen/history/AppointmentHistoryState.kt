package me.bookk.feature.appointments.presentation.screen.history

import me.bookk.core.UsedInSwift
import me.bookk.core.presentation.date.DateLocalizer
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
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.presentation.screen.details.UIAppointmentStatus
import kotlin.uuid.Uuid

interface AppointmentHistoryState {
    val appBar: AppBarState
    val searchField: TextFieldState
    val statusFilter: StatusFilterState
    val periodFilter: PeriodFilterState
    val clientFilter: ClientFilterState
    val employeeFilter: EmployeeFilterState
    val appointments: ListState<AppointmentHistoryItemState>
    val refresh: RefreshState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<AppointmentHistoryDestinations>
}

interface StatusFilterState {
    val chip: FilterChipState
    val picker: MultiSelectPickerState<SimplePickerPresentation<AppointmentStatus>>
}

interface PeriodFilterState {
    val chip: FilterChipState
    val picker: SingleSelectFieldState<SimplePickerPresentation<HistoryPeriod>>
    val customRange: DateRangePickerState
}

interface ClientFilterState {
    val chip: FilterChipState
    var isPickerVisible: Boolean
    var onClientPicked: (Uuid) -> Unit
}

interface EmployeeFilterState {
    val chip: FilterChipState
    val picker: SingleSelectFieldState<SimplePickerPresentation<EmployeeSnapshot?>>
}

class AppointmentHistoryItemState(
    val clientName: String,
    val serviceName: String,
    val scheduledAt: String,
    val earnings: String,
    val status: UIAppointmentStatus,
    val source: Appointment,
    val onItemClick: () -> Unit,
) {

    @UsedInSwift
    val id = source.id

    constructor(
        appointment: Appointment,
        formatter: DateLocalizer.Formatter,
        onItemClick: () -> Unit,
    ) : this(
        clientName = appointment.client.fullName,
        serviceName = appointment.providedServices.joinToString { it.name },
        source = appointment,
        scheduledAt = formatter.format(appointment.date),
        earnings = appointment.finalPrice.toString(),
        status = UIAppointmentStatus(appointment.status),
        onItemClick = onItemClick,
    )
}
