package me.bookk.feature.appointments.presentation.screen.request.edit

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.today
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.icon.phone
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.decreaseQuantity
import me.bookk.designsystem.uistate.increaseQuantity
import me.bookk.designsystem.uistate.selectedUnits
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.designsystem.uistate.unpick
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.DeclineAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.GetAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.UpdateAppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestStatus
import me.bookk.feature.appointments.domain.api.entity.BookingBlocker
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import me.bookk.feature.appointments.presentation.screen.businessHoursError
import me.bookk.feature.appointments.presentation.screen.create.ServicePickerPresentation
import me.bookk.feature.appointments.presentation.screen.create.keepPickedServices
import me.bookk.feature.appointments.presentation.screen.employeeHoursError
import org.koin.core.annotation.InjectedParam
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentRequestEditViewModel(
    @InjectedParam private val requestId: Uuid,
    private val getAppointmentRequest: GetAppointmentRequest,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val getAppointmentOptions: GetAppointmentOptions,
    private val observeAppointmentOptions: ObserveAppointmentOptions,
    private val observeCurrentBusiness: ObserveCurrentBusiness,
    private val observeBusinessEmployees: ObserveBusinessEmployees,
    private val updateAppointmentRequest: UpdateAppointmentRequest,
    private val approveAppointmentRequest: ApproveAppointmentRequest,
    private val declineAppointmentRequest: DeclineAppointmentRequest,
    private val device: DeviceFacade,
    private val clock: Clock,
    dateLocalizer: DateLocalizer,
    stateFactory: AppointmentsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AppointmentRequestEditState =
        stateFactory.createAppointmentRequestEditState().setup()
    private val callAction: AppBarActionState = uiState.appBar.addAction(
        contentDescription = AppointmentsRes.strings.appointments_details_phone.desc(),
        icon = ImageDesc.phone,
        isVisible = false,
        onClick = weakVMClosure { it.onCallClick() },
    )
    private val dateFormat = dateLocalizer.forStyle(DateStyle.SHORT)
    private var request: AppointmentRequest? = null
    private var business: CurrentBusiness? = null
    private var breakTime: Duration? = null
    private var offeredServices: List<ServiceSnapshot> = emptyList()
    private var team: List<EmployeeSnapshot> = emptyList()

    init {
        observeRequest()
        observeBusinessAndBreakTime()
        observeOptions()
        observeEmployees()
        refresh()
    }

    private fun observeRequest() {
        getAppointmentRequest.flow(requestId)
            .filterNotNull()
            .distinctUntilChanged()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { onRequestStored(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun onRequestStored(stored: AppointmentRequest) {
        if (stored.status == AppointmentRequestStatus.PENDING) {
            render(stored)
        } else {
            leave(AppointmentsRes.strings.appointments_request_handled_error.desc())
        }
    }

    private fun render(stored: AppointmentRequest) {
        val hasEdits = isChanged()
        request = stored
        if (!hasEdits) prefill(stored)
        renderServiceOptions()
        renderEmployeeOptions()
        uiState.clientNote = stored.note.takeIf { it.isNotBlank() }?.desc()
        uiState.declineButton.isEnabled = !uiState.declineButton.isLoading
        callAction.isVisible = !stored.client.phone.isNullOrBlank()
        renderBlockedTime()
    }

    private fun prefill(stored: AppointmentRequest) {
        val date = stored.localDate()
        uiState.clientField.text = stored.client.fullName
        prefillServices(stored.services)
        renderPickedEmployee(employeeOption(stored.employee))
        onDatePicked(date.date)
        onTimePicked(date.time)
    }

    private fun AppointmentRequest.localDate(): LocalDateTime {
        return date.toLocalDateTime(TimeZone.currentSystemDefault())
    }

    private fun prefillServices(services: List<ServiceSnapshot>) {
        val picker = uiState.servicePicker
        val counts = services.countsById()
        val requested = services.distinctBy { it.id }.map { ServicePickerPresentation(it) }
        picker.replaceOptions(requested)
        picker.replaceSelected(
            requested.map {
                picker.createPickedItem(it, counts.getValue(it.item.id))
            },
        )
    }

    private fun List<ServiceSnapshot>.countsById(): Map<Uuid, Int> {
        return groupingBy { it.id }.eachCount()
    }

    private fun employeeOption(employee: EmployeeSnapshot): EmployeePickerPresentation {
        return SimplePickerPresentation(employee.id.toString(), employee.fullName.desc(), employee)
    }

    private fun renderPickedEmployee(option: EmployeePickerPresentation?) {
        uiState.employeePicker.selectedItem = option
        uiState.employeePicker.textField.text = option?.domain?.fullName.orEmpty()
    }

    private fun renderServiceOptions() {
        val options = serviceOptions()
        val optionsById = options.associateBy { it.pickerItemId }
        val picker = uiState.servicePicker
        val selected = picker.selectedItems.mapNotNull { picked ->
            optionsById[picked.item.pickerItemId]?.let {
                picker.createPickedItem(it, picked.quantity)
            }
        }
        picker.replaceOptions(options)
        picker.replaceSelected(selected)
        updateTotal()
    }

    private fun serviceOptions(): List<ServicePickerPresentation> {
        val requested = request?.services.orEmpty().distinctBy { it.id }
        val requestedById = requested.associateBy { it.id }
        val offeredIds = offeredServices.map { it.id }.toSet()
        val current = offeredServices.map { requestedById[it.id] ?: it }
        val withdrawn = requested.filterNot { it.id in offeredIds }
        return (current + withdrawn).map { ServicePickerPresentation(it) }
    }

    private fun updateTotal() {
        val services = pickedServices()
        if (services.isEmpty()) {
            uiState.totalLabel = "".desc()
            uiState.totalPrice = ""
        } else {
            val duration = services.fold(Duration.ZERO) { total, service ->
                total + service.duration
            }
            uiState.totalLabel = AppointmentsRes.strings.appointments_edit_total.format(
                duration.toStringDesc(),
            )
            uiState.totalPrice =
                services.map { it.price }.reduce { acc, price -> acc + price }.toString()
        }
        renderApprove()
    }

    private fun pickedServices(): List<ServiceSnapshot> {
        return uiState.servicePicker.selectedUnits().map { it.item }
    }

    private fun renderApprove() {
        val button = uiState.approveButton
        button.text = if (isChanged()) {
            AppointmentsRes.strings.appointments_request_save_and_approve.desc()
        } else {
            DesignSystem.strings.action_approve.desc()
        }
        button.isEnabled = !button.isLoading && canApprove()
    }

    private fun isChanged(): Boolean {
        val stored = request ?: return false
        return isRescheduled(stored) ||
            pickedServices().countsById() != stored.services.countsById()
    }

    private fun isRescheduled(stored: AppointmentRequest): Boolean {
        return pickedDate() != stored.localDate() ||
            pickedEmployee(stored).id != stored.employee.id
    }

    private fun pickedDate(): LocalDateTime? {
        val date = uiState.datePicker.datePicker.pickedDate ?: return null
        val time = uiState.timePicker.timePicker.pickedTime ?: return null
        return LocalDateTime(date, time)
    }

    private fun pickedEmployee(stored: AppointmentRequest): EmployeeSnapshot {
        return uiState.employeePicker.selectedItem?.domain ?: stored.employee
    }

    private fun canApprove(): Boolean {
        return request != null &&
            uiState.servicePicker.selectedItems.isNotEmpty() &&
            uiState.datePicker.textField.isValid &&
            uiState.timePicker.textField.isValid &&
            uiState.blockedTime == null
    }

    private fun renderEmployeeOptions() {
        val assignee = request?.employee ?: return
        val picker = uiState.employeePicker
        val listed = if (team.any { it.id == assignee.id }) team else team + assignee
        val options = listed.map { employeeOption(it) }
        picker.replaceOptions(options)
        renderPickedEmployee(
            options.firstOrNull {
                it.domain.id == picker.selectedItem?.domain?.id
            },
        )
    }

    private fun observeBusinessAndBreakTime() {
        observeCurrentBusiness()
            .filterNotNull()
            .distinctUntilChanged()
            .flatMapLatest { business ->
                getAppointmentSettings.flow(business.id).map { business to it?.breakTime }
            }
            .distinctUntilChanged()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (business, breakTime) -> onBreakTimeLoaded(business, breakTime) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun onBreakTimeLoaded(business: CurrentBusiness, breakTime: Duration?) {
        this.business = business
        this.breakTime = breakTime
        renderBlockedTime()
    }

    private fun renderBlockedTime() {
        val blocker = currentBlocker()
        if (blocker != null) {
            showBlockedTime(blocker)
        } else {
            uiState.blockedTime = null
        }
        renderApprove()
    }

    private fun currentBlocker(): BookingBlocker? {
        val stored = request?.takeUnless { isRescheduled(it) } ?: return null
        val services = pickedServices().ifEmpty { stored.services }
        return stored.copy(services = services)
            .blocker(breakTime, TimeZone.currentSystemDefault())
    }

    private fun showBlockedTime(blocker: BookingBlocker) {
        clearScheduleErrors()
        uiState.blockedTime = blocker.toNotice(
            dateFormat,
            canPickEmployee = canPickAnotherEmployee(),
            onClick = weakVMClosure { it.openAppointment(blocker.appointment) },
        )
    }

    private fun canPickAnotherEmployee(): Boolean {
        return uiState.employeePicker.isVisible && uiState.employeePicker.options.size > 1
    }

    private fun clearScheduleErrors() {
        uiState.datePicker.textField.clearError()
        uiState.timePicker.textField.clearError()
    }

    private fun openAppointment(appointment: Appointment) {
        uiState.navigation.push(
            AppointmentRequestEditDestination.AppointmentDetails(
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

    private fun observeOptions() {
        observeAppointmentOptions()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { onServicesOffered(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun onServicesOffered(services: List<ServiceSnapshot>) {
        offeredServices = services
        renderServiceOptions()
    }

    private fun observeEmployees() {
        combine(observeCurrentBusiness(), observeBusinessEmployees()) { business, employees ->
            employees.takeIf { business?.canViewEmployees == true }
        }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { onEmployeesLoaded(it) }
            .observe()
    }

    private fun onEmployeesLoaded(employees: List<EmployeeSnapshot>?) {
        uiState.employeePicker.isVisible = employees != null
        team = employees.orEmpty()
        renderEmployeeOptions()
        renderBlockedTime()
    }

    private fun refresh() {
        launch(
            key = REFRESH_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { refreshRequestAndOptions() },
            onError = ::onRefreshError,
        )
    }

    private suspend fun refreshRequestAndOptions() {
        getAppointmentRequest.refresh(requestId)
        val stored = getAppointmentRequest.flow(requestId).filterNotNull().first()
        getAppointmentOptions(stored.businessId)
    }

    private fun onRefreshError(error: Throwable) {
        when (error) {
            is GetAppointmentRequest.Error.NotFound -> {
                leave(AppointmentsRes.strings.appointments_request_unavailable_error.desc())
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun onServicesPicked(serviceIds: List<Uuid>) {
        uiState.servicePicker.keepPickedServices(serviceIds)
        onServicesChanged()
    }

    private fun onServicesRemove(services: List<ServicePickerPresentation>) {
        uiState.servicePicker.unpick(services)
        onServicesChanged()
    }

    private fun onServiceQuantityIncreased(service: ServicePickerPresentation) {
        uiState.servicePicker.increaseQuantity(service)
        onServicesChanged()
    }

    private fun onServiceQuantityDecreased(service: ServicePickerPresentation) {
        uiState.servicePicker.decreaseQuantity(service)
        onServicesChanged()
    }

    private fun onServicesChanged() {
        onBookingChanged()
        updateTotal()
    }

    private fun onEmployeePicked(option: EmployeePickerPresentation?) {
        renderPickedEmployee(option)
        onBookingChanged()
    }

    private fun onDatePicked(date: LocalDate) {
        uiState.datePicker.textField.text = dateFormat.format(date)
        uiState.datePicker.datePicker.pickedDate = date
        onBookingChanged()
    }

    private fun onTimePicked(time: LocalTime) {
        uiState.timePicker.textField.text = dateFormat.format(time)
        uiState.timePicker.timePicker.pickedTime = time
        onBookingChanged()
    }

    private fun onBookingChanged() {
        clearScheduleErrors()
        renderBlockedTime()
    }

    private fun onClientClick() {
        val client = request?.client ?: return
        uiState.navigation.push(
            AppointmentRequestEditDestination.ClientDetails(client.id, client.fullName),
        )
    }

    private fun onCallClick() {
        request?.client?.phone?.let { device.dial(it) }
    }

    private fun onApproveClick() {
        val edited = request?.takeIf { isChanged() }?.edited()
        launch(
            key = MUTATION_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.approveButton.startLoading() },
            call = { saveAndApprove(edited) },
            onComplete = { close() },
            onError = ::onApproveError,
            onTerminate = { uiState.approveButton.stopLoading(enable = canApprove()) },
        )
    }

    private fun AppointmentRequest.edited(): AppointmentRequest {
        return copy(
            services = pickedServices(),
            employee = pickedEmployee(this),
            date = pickedInstant(),
        )
    }

    private fun AppointmentRequest.pickedInstant(): Instant {
        val picked = pickedDate()
        if (picked == null || picked == localDate()) return date

        return picked.toInstant(TimeZone.currentSystemDefault())
    }

    private suspend fun saveAndApprove(edited: AppointmentRequest?) {
        edited?.let { updateAppointmentRequest(it) }
        approveAppointmentRequest(requestId)
    }

    private fun close() {
        uiState.notifications.add(PresentationNotification.SuccessHaptic)
        uiState.navigation.push(AppointmentRequestEditDestination.Back)
    }

    private fun onApproveError(error: Throwable) {
        when (error) {
            is UpdateAppointmentRequest.Error.DateIsNotAllowed,
            is ApproveAppointmentRequest.Error.DateNotAllowed,
            -> {
                showDateError(AppointmentsRes.strings.appointments_create_date_error.desc())
            }

            is UpdateAppointmentRequest.Error.EmployeeDateIsNotAllowed,
            is ApproveAppointmentRequest.Error.EmployeeDateNotAllowed,
            -> {
                showDateError(AppointmentsRes.strings.appointments_employee_date_error.desc())
            }

            is UpdateAppointmentRequest.Error.EmployeeLeaving,
            is ApproveAppointmentRequest.Error.EmployeeLeaving,
            -> {
                showDateError(
                    AppointmentsRes.strings.appointments_employee_leaving_error.desc(),
                )
            }

            else -> {
                onTimeRejected(error)
            }
        }
    }

    private fun showDateError(message: StringDesc) {
        uiState.datePicker.textField.showError(message)
    }

    private fun onTimeRejected(error: Throwable) {
        when (error) {
            is UpdateAppointmentRequest.Error.TimeIsNotAllowed -> {
                showTimeError(businessHoursError(error.workingHours, dateFormat))
            }

            is ApproveAppointmentRequest.Error.TimeNotAllowed -> {
                showTimeError(businessHoursError(error.workingHours, dateFormat))
            }

            is UpdateAppointmentRequest.Error.EmployeeTimeIsNotAllowed -> {
                showTimeError(employeeHoursError(error.workingHours, dateFormat))
            }

            is ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed -> {
                showTimeError(employeeHoursError(error.workingHours, dateFormat))
            }

            is UpdateAppointmentRequest.Error.DateInPast,
            is ApproveAppointmentRequest.Error.DateInPast,
            -> {
                showTimeError(
                    AppointmentsRes.strings.appointments_request_time_passed_error.desc(),
                )
            }

            is UpdateAppointmentRequest.Error.AppointmentOverlap,
            is ApproveAppointmentRequest.Error.AppointmentExists,
            -> {
                showTimeError(
                    AppointmentsRes.strings.appointments_request_time_taken_error.desc(),
                )
            }

            else -> {
                onBookingRejected(error)
            }
        }
    }

    private fun showTimeError(message: StringDesc) {
        uiState.timePicker.textField.showError(message)
    }

    private fun onBookingRejected(error: Throwable) {
        when (error) {
            is UpdateAppointmentRequest.Error.InvalidServiceSelection -> {
                showMessage(
                    AppointmentsRes.strings.appointments_create_services_changed_error.desc(),
                )
            }

            is UpdateAppointmentRequest.Error.ServiceNotFound -> {
                showMessage(
                    AppointmentsRes.strings.appointments_complete_service_not_found_error.desc(),
                )
                refresh()
            }

            is UpdateAppointmentRequest.Error.EmployeeNotFound,
            is ApproveAppointmentRequest.Error.EmployeeNotFound,
            -> {
                showMessage(AppointmentsRes.strings.appointments_employee_not_found_error.desc())
            }

            is UpdateAppointmentRequest.Error.EmployeeSuspended,
            is ApproveAppointmentRequest.Error.EmployeeSuspended,
            -> {
                showMessage(
                    AppointmentsRes.strings.appointments_details_employee_suspended_error.desc(),
                )
            }

            is UpdateAppointmentRequest.Error.ConcurrentModification -> {
                showMessage(AppointmentsRes.strings.appointments_request_changed_error.desc())
                refresh()
            }

            else -> {
                onRequestRejected(error)
            }
        }
    }

    private fun showMessage(message: StringDesc) {
        uiState.notifications.add(PresentationNotification.Message.simple(message))
    }

    private fun onRequestRejected(error: Throwable) {
        when (error) {
            is UpdateAppointmentRequest.Error.AlreadyApproved,
            is UpdateAppointmentRequest.Error.AlreadyDeclined,
            is ApproveAppointmentRequest.Error.AlreadyApproved,
            is ApproveAppointmentRequest.Error.AlreadyDeclined,
            is DeclineAppointmentRequest.Error,
            -> {
                leave(AppointmentsRes.strings.appointments_request_handled_error.desc())
            }

            is UpdateAppointmentRequest.Error.RequestNotFound -> {
                leave(AppointmentsRes.strings.appointments_request_unavailable_error.desc())
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun leave(message: StringDesc) {
        uiState.notifications.add(
            PresentationNotification.GlobalMessage(
                text = message,
                state = PresentationNotification.GlobalMessage.State.ERROR,
            ),
        )
        uiState.navigation.push(AppointmentRequestEditDestination.Back)
    }

    private fun onDeclineClick() {
        uiState.notifications.add(
            PresentationNotification.InputMessage(
                title = DesignSystem.strings.action_confirm.desc(),
                message = AppointmentsRes.strings.appointments_request_decline.desc(),
                placeholder = AppointmentsRes.strings.appointments_details_cancel_reason.desc(),
                cancelText = DesignSystem.strings.action_ignore.desc(),
                confirmText = DesignSystem.strings.action_confirm.desc(),
                confirmActionType = ActionType.NEGATIVE,
                onConfirm = weakVMClosure { vm, reason -> vm.onDeclineConfirmed(reason) },
            ),
        )
    }

    private fun onDeclineConfirmed(reason: String) {
        val businessId = request?.businessId ?: return
        launch(
            key = MUTATION_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.declineButton.startLoading() },
            call = { declineAppointmentRequest(requestId, businessId, reason) },
            onComplete = { close() },
            onError = ::onRequestRejected,
            onTerminate = { uiState.declineButton.stopLoading() },
        )
    }

    private fun AppointmentRequestEditState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_request_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(AppointmentRequestEditDestination.Back)
        }

        clientField.label = AppointmentsRes.strings.appointments_create_client.desc()
        clientField.readOnly = true
        onClientClick = weakVMClosure { it.onClientClick() }

        servicePicker.pickerTitle = AppointmentsRes.strings.appointments_create_services.desc()
        servicePicker.pickerType = SingleSelectFieldState.PickerType.SCREEN
        servicePicker.addItemText = AppointmentsRes.strings.appointments_create_services_add.desc()
        servicePicker.placeholder =
            AppointmentsRes.strings.appointments_create_services_empty.desc()
        onServicesPicked = weakVMClosure { vm, ids -> vm.onServicesPicked(ids) }
        servicePicker.onItemsRemoveRequested = weakVMClosure { vm, items ->
            vm.onServicesRemove(items)
        }
        servicePicker.isQuantityEditable = true
        servicePicker.onQuantityIncreaseRequested = weakVMClosure { vm, item ->
            vm.onServiceQuantityIncreased(item)
        }
        servicePicker.onQuantityDecreaseRequested = weakVMClosure { vm, item ->
            vm.onServiceQuantityDecreased(item)
        }

        employeePicker.isVisible = observeCurrentBusiness.snapshot()?.canViewEmployees == true
        employeePicker.pickerType = SingleSelectFieldState.PickerType.SCREEN
        employeePicker.pickerTitle = AppointmentsRes.strings.appointments_details_employee.desc()
        employeePicker.textField.label =
            AppointmentsRes.strings.appointments_details_employee.desc()
        employeePicker.onItemPicked = weakVMClosure { vm, option: EmployeePickerPresentation? ->
            vm.onEmployeePicked(option)
        }

        datePicker.datePicker.minDate = LocalDate.today()
        datePicker.textField.label = AppointmentsRes.strings.appointments_create_date.desc()
        datePicker.datePicker.onDatePicked = weakVMClosure { vm, date -> vm.onDatePicked(date) }

        timePicker.textField.label = AppointmentsRes.strings.appointments_create_time.desc()
        timePicker.timePicker.onTimePicked = weakVMClosure { vm, time -> vm.onTimePicked(time) }

        approveButton.text = DesignSystem.strings.action_approve.desc()
        approveButton.isEnabled = false
        approveButton.onClick = weakVMClosure { it.onApproveClick() }

        declineButton.text = AppointmentsRes.strings.appointments_request_decline_action.desc()
        declineButton.isEnabled = false
        declineButton.onClick = weakVMClosure { it.onDeclineClick() }
    }

    private companion object {
        const val REFRESH_KEY = "appointment-request-edit-refresh"
        const val MUTATION_KEY = "appointment-request-edit-mutation"
    }
}
