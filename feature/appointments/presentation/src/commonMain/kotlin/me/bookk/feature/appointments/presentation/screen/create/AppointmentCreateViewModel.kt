package me.bookk.feature.appointments.presentation.screen.create

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.today
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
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
import me.bookk.feature.appointments.domain.api.CreateAppointment
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.GetClientSnapshot
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.entity.AppointmentDraft
import me.bookk.feature.appointments.domain.api.entity.ClientSnapshot
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import me.bookk.feature.appointments.presentation.screen.businessHoursError
import me.bookk.feature.appointments.presentation.screen.employeeHoursError
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class AppointmentCreateViewModel(
    @InjectedParam private val businessId: Uuid,
    private val getAppointmentOptions: GetAppointmentOptions,
    private val observeAppointmentOptions: ObserveAppointmentOptions,
    private val getClientSnapshot: GetClientSnapshot,
    private val createAppointment: CreateAppointment,
    dateLocalizer: DateLocalizer,
    stateFactory: AppointmentsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AppointmentCreateState = stateFactory.createAppointmentCreateState().setup()
    private val create: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_create.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onCreateClick() },
    )
    private val dateFormat = dateLocalizer.forStyle(DateStyle.SHORT)
    private var selectedClient: ClientSnapshot? = null

    init {
        observeOptions()
        refreshOptions()
    }

    private fun observeOptions() {
        observeAppointmentOptions()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderOptions(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun refreshOptions() {
        launch(
            key = OPTIONS_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { getAppointmentOptions(businessId) },
            onError = { handleError(it) },
        )
    }

    private fun renderOptions(options: List<ServiceSnapshot>) {
        val services = options.servicePickerOptions()
        val servicesById = services.associateBy { it.pickerItemId }
        val selected = uiState.servicePicker.selectedItems.mapNotNull { picked ->
            servicesById[picked.item.pickerItemId]?.let {
                uiState.servicePicker.createPickedItem(it, picked.quantity)
            }
        }
        uiState.servicePicker.replaceOptions(services)
        uiState.servicePicker.replaceSelected(selected)
        updateSubtotal()
        invalidateButton()
    }

    private fun onClientPicked(clientId: Uuid) {
        uiState.isClientPickerVisible = false
        launch(
            key = CLIENT_KEY,
            launchIn = DispatcherProvider.io,
            call = { getClientSnapshot(clientId) },
            onComplete = { selectClient(it) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun selectClient(client: ClientSnapshot) {
        selectedClient = client
        uiState.clientField.text = client.fullName
        invalidateButton()
    }

    private fun onServicesPicked(serviceIds: List<Uuid>) {
        uiState.servicePicker.keepPickedServices(serviceIds)
        updateSubtotal()
        invalidateButton()
    }

    private fun onServicesRemove(services: List<ServicePickerPresentation>) {
        uiState.servicePicker.unpick(services)
        updateSubtotal()
        invalidateButton()
    }

    private fun onServiceQuantityIncreased(service: ServicePickerPresentation) {
        uiState.servicePicker.increaseQuantity(service)
        updateSubtotal()
    }

    private fun onServiceQuantityDecreased(service: ServicePickerPresentation) {
        uiState.servicePicker.decreaseQuantity(service)
        updateSubtotal()
        invalidateButton()
    }

    private fun updateSubtotal() {
        val items = uiState.servicePicker.selectedUnits()
        if (items.isEmpty()) {
            uiState.subtotalLabel = "".desc()
            uiState.subtotalPrice = ""
        } else {
            val total = items.map { it.item.price }.reduce { acc, money -> acc + money }
            uiState.subtotalLabel =
                AppointmentsRes.plurals.appointments_create_subtotal.format(items.size, items.size)
            uiState.subtotalPrice = total.toString()
        }
    }

    private fun onDatePicked(date: LocalDate) {
        uiState.timePicker.textField.clearError()
        uiState.datePicker.textField.clearError()
        uiState.datePicker.textField.text = dateFormat.format(date)
        uiState.datePicker.datePicker.pickedDate = date
        invalidateButton()
    }

    private fun onTimePicked(date: LocalTime) {
        uiState.timePicker.textField.clearError()
        uiState.datePicker.textField.clearError()
        uiState.timePicker.textField.text = dateFormat.format(date)
        uiState.timePicker.timePicker.pickedTime = date
        invalidateButton()
    }

    private fun invalidateButton() {
        create.isEnabled = !create.isLoading &&
            selectedClient != null &&
            uiState.servicePicker.selectedItems.isNotEmpty() &&
            uiState.datePicker.datePicker.pickedDate != null &&
            uiState.timePicker.timePicker.pickedTime != null &&
            uiState.datePicker.textField.isValid &&
            uiState.timePicker.textField.isValid
    }

    private fun onCreateClick() {
        val client = selectedClient ?: return
        val services = uiState.servicePicker.selectedUnits()
        val date = uiState.datePicker.datePicker.pickedDate ?: return
        val time = uiState.timePicker.timePicker.pickedTime ?: return

        val draft = AppointmentDraft(
            businessId = businessId,
            client = client,
            services = services.map { it.item },
            date = LocalDateTime(date, time),
            note = uiState.note.text,
        )

        launch(
            key = CREATE_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { create.startLoading() },
            call = { createAppointment(draft) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(AppointmentCreateDestination.Back)
            },
            onError = {
                when (it) {
                    is CreateAppointment.Error.AppointmentOverlap -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_overlap_error.desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.NotAnEmployee -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_not_employee_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.DateIsNotAllowed -> {
                        uiState.datePicker.textField.showError(
                            AppointmentsRes.strings.appointments_create_date_error.desc(),
                        )
                        create.isEnabled = false
                    }

                    is CreateAppointment.Error.PriceChanged -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_price_changed_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.DurationChanged -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_duration_changed_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.ServicesChanged -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_services_changed_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.ServiceNotFound -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings
                                    .appointments_complete_service_not_found_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.EmptyServices -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_empty_services_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.DateInPast -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_date_in_past_error.desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.OfferAlreadyUsed -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_create_offer_used_error.desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.EmployeeNotFound -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_employee_not_found_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.ClientNotFound -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings.appointments_client_not_found_error.desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.EmployeeSuspended -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                AppointmentsRes.strings
                                    .appointments_details_employee_suspended_error
                                    .desc(),
                            ),
                        )
                    }

                    is CreateAppointment.Error.TimeIsNotAllowed -> {
                        uiState.timePicker.textField.showError(
                            businessHoursError(it.workingHours, dateFormat),
                        )
                        create.isEnabled = false
                    }

                    is CreateAppointment.Error.EmployeeDateIsNotAllowed -> {
                        uiState.datePicker.textField.showError(
                            AppointmentsRes.strings.appointments_employee_date_error.desc(),
                        )
                        create.isEnabled = false
                    }

                    is CreateAppointment.Error.EmployeeTimeIsNotAllowed -> {
                        uiState.timePicker.textField.showError(
                            employeeHoursError(it.workingHours, dateFormat),
                        )
                        create.isEnabled = false
                    }

                    else -> {
                        uiState.notifications.add(it.notification())
                    }
                }
            },
            onTerminate = {
                create.stopLoading()
                invalidateButton()
            },
        )
    }

    private fun AppointmentCreateState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_create_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(AppointmentCreateDestination.Back)
        }

        clientField.label = AppointmentsRes.strings.appointments_create_client.desc()
        clientField.placeholder =
            AppointmentsRes.strings.appointments_create_client_placeholder.desc()
        clientField.readOnly = true
        onClientFieldClick = weakVMClosure { it.uiState.isClientPickerVisible = true }
        onClientPicked = weakVMClosure { vm, clientId -> vm.onClientPicked(clientId) }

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

        datePicker.datePicker.minDate = LocalDate.today()
        datePicker.textField.label = AppointmentsRes.strings.appointments_create_date.desc()
        datePicker.textField.placeholder =
            AppointmentsRes.strings.appointments_create_date_placeholder.desc()
        datePicker.datePicker.onDatePicked = weakVMClosure { vm, date -> vm.onDatePicked(date) }

        timePicker.textField.label = AppointmentsRes.strings.appointments_create_time.desc()
        timePicker.textField.placeholder =
            AppointmentsRes.strings.appointments_create_time_placeholder.desc()
        timePicker.timePicker.onTimePicked = weakVMClosure { vm, time -> vm.onTimePicked(time) }

        note.placeholder = AppointmentsRes.strings.appointments_create_note.desc()
    }

    private companion object {
        const val OPTIONS_KEY = "appointment-create-options"
        const val CREATE_KEY = "appointment-create"
        const val CLIENT_KEY = "appointment-create-client"
    }
}
