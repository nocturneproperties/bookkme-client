package me.bookk.feature.appointments.presentation.screen.edit

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.take
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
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
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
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
import me.bookk.feature.appointments.domain.api.CancelAppointment
import me.bookk.feature.appointments.domain.api.GetAppointment
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.UpdateAppointment
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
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
import kotlin.uuid.Uuid

class AppointmentEditViewModel(
    @InjectedParam private val appointmentId: Uuid,
    private val getAppointment: GetAppointment,
    private val getAppointmentOptions: GetAppointmentOptions,
    private val observeAppointmentOptions: ObserveAppointmentOptions,
    private val observeCurrentBusiness: ObserveCurrentBusiness,
    private val observeBusinessEmployees: ObserveBusinessEmployees,
    private val updateAppointment: UpdateAppointment,
    private val cancelAppointment: CancelAppointment,
    dateLocalizer: DateLocalizer,
    private val clock: Clock,
    stateFactory: AppointmentsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AppointmentEditState = stateFactory.createAppointmentEditState().setup()
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onSaveClick() },
    )
    private val dateFormat = dateLocalizer.forStyle(DateStyle.SHORT)
    private var appointment: Appointment? = null

    init {
        observeAppointment()
    }

    private fun observeAppointment() {
        getAppointment.flow(appointmentId)
            .filterNotNull()
            .take(1)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { prefill(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun prefill(appointment: Appointment) {
        this.appointment = appointment
        uiState.clientField.text = appointment.client.fullName
        prefillServices(appointment.services)
        prefillEmployee(appointment.employee)
        onDatePicked(appointment.date.date)
        onTimePicked(appointment.date.time)
        uiState.note.text = appointment.note
        uiState.cancelButton.isVisible =
            appointment.canBeCancelled(clock.now(), TimeZone.currentSystemDefault())
        observeOptions()
        refreshOptions(appointment.businessId)
        observeEmployees()
    }

    private fun prefillServices(services: List<ServiceSnapshot>) {
        val picker = uiState.servicePicker
        val counts = services.groupingBy { it.id }.eachCount()
        val booked = services.distinctBy { it.id }.map { ServicePickerPresentation(it) }
        picker.replaceOptions(booked)
        picker.replaceSelected(
            booked.map {
                picker.createPickedItem(it, counts.getValue(it.item.id))
            },
        )
        updateTotal()
    }

    private fun prefillEmployee(employee: EmployeeSnapshot) {
        val option = employeeOption(employee)
        uiState.employeePicker.replaceOptions(listOf(option))
        renderPickedEmployee(option)
    }

    private fun employeeOption(employee: EmployeeSnapshot): EmployeePickerPresentation {
        return SimplePickerPresentation(employee.id.toString(), employee.fullName.desc(), employee)
    }

    private fun renderPickedEmployee(option: EmployeePickerPresentation?) {
        uiState.employeePicker.selectedItem = option
        uiState.employeePicker.textField.text = option?.domain?.fullName.orEmpty()
    }

    private fun observeOptions() {
        observeAppointmentOptions()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderOptions(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun refreshOptions(businessId: Uuid) {
        launch(
            key = OPTIONS_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { getAppointmentOptions(businessId) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun renderOptions(offered: List<ServiceSnapshot>) {
        val booked = appointment?.services.orEmpty().distinctBy { it.id }
        val options = serviceOptions(booked, offered)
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

    private fun serviceOptions(
        booked: List<ServiceSnapshot>,
        offered: List<ServiceSnapshot>,
    ): List<ServicePickerPresentation> {
        val bookedById = booked.associateBy { it.id }
        val offeredIds = offered.map { it.id }.toSet()
        val current = offered.map { bookedById[it.id] ?: it }
        val withdrawn = booked.filterNot { it.id in offeredIds }
        return (current + withdrawn).map { ServicePickerPresentation(it) }
    }

    private fun observeEmployees() {
        combine(observeCurrentBusiness(), observeBusinessEmployees()) { business, employees ->
            employees.takeIf { business?.canViewEmployees == true }
        }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderEmployees(it) }
            .observe()
    }

    private fun renderEmployees(employees: List<EmployeeSnapshot>?) {
        val picker = uiState.employeePicker
        picker.isVisible = employees != null
        val assignee = appointment?.employee ?: return
        val team = employees.orEmpty()
        val listed = if (team.any { it.id == assignee.id }) team else team + assignee
        val options = listed.map { employeeOption(it) }
        picker.replaceOptions(options)
        renderPickedEmployee(
            options.firstOrNull {
                it.domain.id == picker.selectedItem?.domain?.id
            },
        )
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
        clearScheduleErrors()
        updateTotal()
    }

    private fun updateTotal() {
        val services = uiState.servicePicker.selectedUnits().map { it.item }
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
        invalidateSave()
    }

    private fun onEmployeePicked(option: EmployeePickerPresentation?) {
        renderPickedEmployee(option)
        clearScheduleErrors()
    }

    private fun onDatePicked(date: LocalDate) {
        uiState.datePicker.textField.text = dateFormat.format(date)
        uiState.datePicker.datePicker.pickedDate = date
        clearScheduleErrors()
    }

    private fun onTimePicked(time: LocalTime) {
        uiState.timePicker.textField.text = dateFormat.format(time)
        uiState.timePicker.timePicker.pickedTime = time
        clearScheduleErrors()
    }

    private fun clearScheduleErrors() {
        uiState.datePicker.textField.clearError()
        uiState.timePicker.textField.clearError()
        invalidateSave()
    }

    private fun invalidateSave() {
        save.isEnabled = !save.isLoading && canSave()
    }

    private fun canSave(): Boolean {
        return appointment != null &&
            uiState.servicePicker.selectedItems.isNotEmpty() &&
            uiState.datePicker.textField.isValid &&
            uiState.timePicker.textField.isValid
    }

    private fun onSaveClick() {
        val original = appointment ?: return
        val edited = editedAppointment(original) ?: return
        if (reopens(original, edited)) {
            confirmReopening(edited)
        } else {
            save(edited)
        }
    }

    private fun editedAppointment(original: Appointment): Appointment? {
        val date = uiState.datePicker.datePicker.pickedDate ?: return null
        val time = uiState.timePicker.timePicker.pickedTime ?: return null
        return original.copy(
            services = uiState.servicePicker.selectedUnits().map { it.item },
            employee = uiState.employeePicker.selectedItem?.domain ?: original.employee,
            date = LocalDateTime(date, time),
            note = uiState.note.text,
        )
    }

    private fun reopens(original: Appointment, edited: Appointment): Boolean {
        val reschedules = edited.date != original.date || edited.employee.id != original.employee.id
        return original.status != AppointmentStatus.SCHEDULED && reschedules
    }

    private fun confirmReopening(edited: Appointment) {
        uiState.notifications.add(
            PresentationNotification.Message(
                title = AppointmentsRes.strings.appointments_edit_reopen_title.desc(),
                message = AppointmentsRes.strings.appointments_edit_reopen_message.desc(),
                buttons = listOf(
                    ButtonDescriptor(
                        DesignSystem.strings.action_cancel.desc(),
                        actionType = ActionType.CANCEL,
                    ),
                    ButtonDescriptor(
                        DesignSystem.strings.action_save.desc(),
                        actionType = ActionType.POSITIVE,
                        onClick = weakVMClosure { it.save(edited) },
                    ),
                ),
            ),
        )
    }

    private fun save(edited: Appointment) {
        launch(
            key = MUTATION_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = { updateAppointment(edited) },
            onComplete = { close() },
            onError = ::onSaveError,
            onTerminate = { save.stopLoading(enable = canSave()) },
        )
    }

    private fun close() {
        uiState.notifications.add(PresentationNotification.SuccessHaptic)
        uiState.navigation.push(AppointmentEditDestination.Back)
    }

    private fun onSaveError(error: Throwable) {
        when (error) {
            is UpdateAppointment.Error.DateIsNotAllowed -> {
                showDateError(AppointmentsRes.strings.appointments_create_date_error.desc())
            }

            is UpdateAppointment.Error.EmployeeDateIsNotAllowed -> {
                showDateError(AppointmentsRes.strings.appointments_employee_date_error.desc())
            }

            is UpdateAppointment.Error.TimeIsNotAllowed -> {
                showTimeError(businessHoursError(error.workingHours, dateFormat))
            }

            is UpdateAppointment.Error.EmployeeTimeIsNotAllowed -> {
                showTimeError(employeeHoursError(error.workingHours, dateFormat))
            }

            else -> {
                onSaveRejected(error)
            }
        }
    }

    private fun showDateError(message: StringDesc) {
        uiState.datePicker.textField.showError(message)
    }

    private fun showTimeError(message: StringDesc) {
        uiState.timePicker.textField.showError(message)
    }

    private fun onSaveRejected(error: Throwable) {
        when (error) {
            is UpdateAppointment.Error.DateInPast -> {
                showMessage(AppointmentsRes.strings.appointments_date_in_past_error.desc())
            }

            is UpdateAppointment.Error.AppointmentOverlap -> {
                showMessage(AppointmentsRes.strings.appointments_create_overlap_error.desc())
            }

            is UpdateAppointment.Error.InvalidServiceSelection -> {
                showMessage(
                    AppointmentsRes.strings.appointments_create_services_changed_error.desc(),
                )
            }

            is UpdateAppointment.Error.ServiceNotFound -> {
                showMessage(
                    AppointmentsRes.strings.appointments_complete_service_not_found_error.desc(),
                )
                appointment?.let { refreshOptions(it.businessId) }
            }

            is UpdateAppointment.Error.EmployeeNotFound -> {
                showMessage(AppointmentsRes.strings.appointments_employee_not_found_error.desc())
            }

            is UpdateAppointment.Error.EmployeeSuspended -> {
                showMessage(
                    AppointmentsRes.strings.appointments_details_employee_suspended_error.desc(),
                )
            }

            is UpdateAppointment.Error.EditWindowClosed,
            is UpdateAppointment.Error.AppointmentNotScheduled,
            -> {
                leaveStale(AppointmentsRes.strings.appointments_edit_window_closed_error.desc())
            }

            is UpdateAppointment.Error.ConcurrentModification -> {
                leaveStale(
                    AppointmentsRes.strings.appointments_concurrent_modification_error.desc(),
                )
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun showMessage(message: StringDesc) {
        uiState.notifications.add(PresentationNotification.Message.simple(message))
    }

    private fun leaveStale(message: StringDesc) {
        uiState.notifications.add(
            PresentationNotification.GlobalMessage(
                text = message,
                state = PresentationNotification.GlobalMessage.State.ERROR,
            ),
        )
        launch(
            key = REFRESH_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { getAppointment.refresh(appointmentId) },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { uiState.navigation.push(AppointmentEditDestination.Back) },
        )
    }

    private fun onCancelClick() {
        uiState.notifications.add(
            PresentationNotification.InputMessage(
                title = DesignSystem.strings.action_confirm.desc(),
                message = AppointmentsRes.strings.appointments_details_cancel.desc(),
                placeholder = AppointmentsRes.strings.appointments_details_cancel_reason.desc(),
                cancelText = DesignSystem.strings.action_ignore.desc(),
                confirmText = DesignSystem.strings.action_cancel.desc(),
                confirmActionType = ActionType.NEGATIVE,
                onConfirm = weakVMClosure { vm, reason -> vm.onCancellationApproved(reason) },
            ),
        )
    }

    private fun onCancellationApproved(reason: String) {
        val businessId = appointment?.businessId ?: return
        launch(
            key = MUTATION_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.cancelButton.startLoading() },
            call = { cancelAppointment(appointmentId, businessId, reason) },
            onComplete = { close() },
            onError = ::onCancelError,
            onTerminate = { uiState.cancelButton.stopLoading() },
        )
    }

    private fun onCancelError(error: Throwable) {
        when (error) {
            is CancelAppointment.Error -> {
                leaveStale(AppointmentsRes.strings.appointments_edit_window_closed_error.desc())
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun AppointmentEditState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_edit_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(AppointmentEditDestination.Back)
        }

        clientField.label = AppointmentsRes.strings.appointments_create_client.desc()
        clientField.readOnly = true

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

        note.placeholder = AppointmentsRes.strings.appointments_create_note.desc()

        cancelButton.isVisible = false
        cancelButton.text = AppointmentsRes.strings.appointments_edit_cancel.desc()
        cancelButton.onClick = weakVMClosure { it.onCancelClick() }
    }

    private companion object {
        const val OPTIONS_KEY = "appointment-edit-options"
        const val MUTATION_KEY = "appointment-edit-mutation"
        const val REFRESH_KEY = "appointment-edit-refresh"
    }
}
