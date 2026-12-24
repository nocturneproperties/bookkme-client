package me.bookk.feature.appointments.presentation.screen.request

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.listPager
import me.bookk.designsystem.convenience.resetListOnChange
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest.Error
import me.bookk.feature.appointments.domain.api.DeclineAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.BookingBlocker
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import me.bookk.feature.appointments.presentation.screen.businessHoursError
import me.bookk.feature.appointments.presentation.screen.employeeHoursError
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestDestinations.Back
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.uuid.Uuid

class AppointmentRequestViewModel(
    private val getAssignedAppointmentRequests: GetAssignedAppointmentRequests,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val approveAppointmentRequest: ApproveAppointmentRequest,
    private val declineAppointmentRequest: DeclineAppointmentRequest,
    private val observeCurrentBusiness: ObserveCurrentBusiness,
    private val clock: Clock,
    stateFactory: AppointmentsStateFactory,
    dateLocalizer: DateLocalizer,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AppointmentRequestState = stateFactory.createAppointmentRequestState().setup()

    private val timeFormatter = dateLocalizer.forStyle(DateStyle.SHORT)
    private val dateFormatter = dateLocalizer.forStyle(DateStyle.D_MMM_YYYY_RELATIVE)
    private var business: CurrentBusiness? = null

    private val requestPages = listPager(
        uiState.requests,
        uiState.notifications,
        getAssignedAppointmentRequests,
        uiState.refresh,
    )

    init {
        observeRequests()
        loadRequestsOfCurrentBusiness()
    }

    private fun AppointmentRequestState.setup() = apply {
        appBar.title = AppointmentsRes.strings.appointments_requests.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        requests.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = AppointmentsRes.strings.appointments_request_empty.desc(),
        )
    }

    private fun observeRequests() {
        currentBusiness()
            .flatMapLatest { business ->
                combine(
                    getAssignedAppointmentRequests.flow(business.id),
                    getAppointmentSettings.flow(business.id),
                ) { requests, settings -> PendingRequests(business, requests, settings?.breakTime) }
            }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderRequests(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun currentBusiness(): Flow<CurrentBusiness> {
        return observeCurrentBusiness()
            .filterNotNull()
            .distinctUntilChanged()
    }

    private fun renderRequests(pending: PendingRequests) {
        business = pending.business
        if (pending.requests.isEmpty() && uiState.requests.isInitialLoading) return

        val lastIndex = pending.requests.lastIndex
        val items = pending.requests.mapIndexed { index, request ->
            itemOf(request, pending.breakTime).apply {
                isFirst = index == 0
                isLast = index == lastIndex
            }
        }
        uiState.requests.replace(items)
    }

    private fun itemOf(
        request: AppointmentRequest,
        breakTime: Duration?,
    ): AppointmentRequestItemState {
        val id = request.id.toString()
        val blocker = request.blocker(breakTime, TimeZone.currentSystemDefault())
        val item = uiState.requests.items.find { it.id == id }
            ?: uiState.createAppointmentRequestItemState()
        return item.apply {
            this.id = id
            clientName = request.client.fullName
            schedule = scheduleOf(request)
            scheduleColor = if (blocker != null) ColorToken.Error else ColorToken.PrimaryText
            total = totalOf(request)
            note = request.note.takeIf { it.isNotBlank() }
            services = servicesByGroup(request)
            blockedTime = blocker?.let { blockedTimeOf(it) }
            onClick = weakVMClosure { it.openRequest(request.id) }
            renderActions(request, isBlocked = blocker != null)
        }
    }

    private fun scheduleOf(request: AppointmentRequest): StringDesc {
        val timeZone = TimeZone.currentSystemDefault()
        val start = request.date.toLocalDateTime(timeZone)
        val end = (request.date + durationOf(request)).toLocalDateTime(timeZone)
        return AppointmentsRes.strings.appointments_request_schedule.format(
            dateFormatter.format(start.date, relative = true),
            timeFormatter.format(start.time),
            timeFormatter.format(end.time),
        )
    }

    private fun durationOf(request: AppointmentRequest): Duration {
        return request.services.fold(Duration.ZERO) { total, service -> total + service.duration }
    }

    private fun totalOf(request: AppointmentRequest): StringDesc {
        return AppointmentsRes.strings.appointments_request_total.format(
            request.total,
            durationOf(request).toStringDesc(),
        )
    }

    private fun servicesByGroup(request: AppointmentRequest): String {
        return request.services
            .groupBy { it.groupId }
            .values
            .joinToString("\n") { groupLine(it) }
    }

    private fun groupLine(services: List<ServiceSnapshot>): String {
        val names = services.joinToString { it.name }
        val groupName = services.first().groupName
        return if (groupName.isBlank()) names else "$groupName: $names"
    }

    private fun blockedTimeOf(blocker: BookingBlocker): BlockedTimePresentation {
        return blocker.toPresentation(
            timeFormatter,
            onClick = weakVMClosure { it.openAppointment(blocker.appointment) },
        )
    }

    private fun openAppointment(appointment: Appointment) {
        uiState.navigation.push(
            AppointmentRequestDestinations.AppointmentDetails(
                appointmentId = appointment.id,
                reference = appointment.reference?.value,
                canEdit = canEdit(appointment),
            ),
        )
    }

    private fun canEdit(appointment: Appointment): Boolean {
        val business = business ?: return false

        return appointment.canBeEditedBy(business, clock.now(), TimeZone.currentSystemDefault())
    }

    private fun openRequest(requestId: Uuid) {
        uiState.navigation.push(AppointmentRequestDestinations.Request(requestId))
    }

    private fun AppointmentRequestItemState.renderActions(
        request: AppointmentRequest,
        isBlocked: Boolean,
    ) {
        approveButton.text = DesignSystem.strings.action_approve.desc()
        approveButton.isVisible = !isBlocked
        approveButton.onClick = weakVMClosure { it.onApprove(request.id) }
        changeTimeButton.text = AppointmentsRes.strings.appointments_request_change_time.desc()
        changeTimeButton.isVisible = isBlocked
        changeTimeButton.onClick = weakVMClosure { it.openRequest(request.id) }
        declineButton.text = DesignSystem.strings.action_decline.desc()
        declineButton.onClick = weakVMClosure { it.onDeclineRequested(request) }
    }

    private fun loadRequestsOfCurrentBusiness() {
        currentBusiness()
            .map { it.id }
            .flowOn(DispatcherProvider.io)
            .resetListOnChange(uiState.requests)
            .safeOnEach { loadRequests(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun loadRequests(businessId: Uuid) {
        requestPages.load(businessId)
        refreshBreakTime(businessId)
    }

    private fun refreshBreakTime(businessId: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getAppointmentSettings.refresh(businessId) },
            onError = { handleError(it) },
        )
    }

    private fun onApprove(requestId: Uuid) {
        val item = uiState.requests.items.find { it.id == requestId.toString() } ?: return
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { item.approveButton.startLoading() },
            call = { approveAppointmentRequest(requestId) },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = {
                val resource = when (val error = it as? Error) {
                    is Error.AppointmentExists -> {
                        AppointmentsRes.strings.appointments_request_overlap_error.desc()
                    }

                    is Error.DateInPast -> {
                        AppointmentsRes.strings.appointments_request_in_past.desc()
                    }

                    is Error.DateNotAllowed -> {
                        AppointmentsRes.strings.appointments_request_date_error.desc()
                    }

                    is Error.TimeNotAllowed -> {
                        businessHoursError(error.workingHours, timeFormatter)
                    }

                    is Error.EmployeeDateNotAllowed -> {
                        AppointmentsRes.strings.appointments_employee_date_error.desc()
                    }

                    is Error.EmployeeTimeNotAllowed -> {
                        employeeHoursError(error.workingHours, timeFormatter)
                    }

                    is Error.EmployeeSuspended -> {
                        AppointmentsRes.strings.appointments_details_employee_suspended_error.desc()
                    }

                    is Error.EmployeeNotFound -> {
                        AppointmentsRes.strings.appointments_employee_not_found_error.desc()
                    }

                    is Error.EmployeeLeaving -> {
                        AppointmentsRes.strings.appointments_employee_leaving_error.desc()
                    }

                    is Error.AlreadyApproved,
                    is Error.AlreadyDeclined,
                    -> {
                        AppointmentsRes.strings.appointments_request_handled_error.desc()
                    }

                    null -> {
                        null
                    }
                }
                if (resource != null) {
                    uiState.notifications.add(PresentationNotification.Message.simple(resource))
                } else {
                    uiState.notifications.add(it.notification())
                }
            },
            onTerminate = { item.approveButton.stopLoading() },
        )
    }

    private fun onDecline(request: AppointmentRequest, reason: String) {
        val item = uiState.requests.items.find { it.id == request.id.toString() } ?: return
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { item.declineButton.startLoading() },
            call = { declineAppointmentRequest(request.id, request.businessId, reason) },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = ::onDeclineError,
            onTerminate = { item.declineButton.stopLoading() },
        )
    }

    private fun onDeclineError(error: Throwable) {
        when (error) {
            is DeclineAppointmentRequest.Error -> {
                uiState.notifications.add(
                    PresentationNotification.Message.simple(
                        AppointmentsRes.strings.appointments_request_handled_error.desc(),
                    ),
                )
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun onDeclineRequested(request: AppointmentRequest) {
        uiState.notifications.add(
            PresentationNotification.InputMessage(
                title = DesignSystem.strings.action_confirm.desc(),
                message = AppointmentsRes.strings.appointments_request_decline.desc(),
                placeholder = AppointmentsRes.strings.appointments_details_cancel_reason.desc(),
                cancelText = DesignSystem.strings.action_ignore.desc(),
                confirmText = DesignSystem.strings.action_confirm.desc(),
                confirmActionType = ActionType.NEGATIVE,
                onConfirm = weakVMClosure { vm, reason -> vm.onDecline(request, reason) },
            ),
        )
    }
}

private class PendingRequests(
    val business: CurrentBusiness,
    val requests: List<AppointmentRequest>,
    val breakTime: Duration?,
)
