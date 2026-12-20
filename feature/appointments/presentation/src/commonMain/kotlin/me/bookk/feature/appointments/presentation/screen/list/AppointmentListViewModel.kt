package me.bookk.feature.appointments.presentation.screen.list

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.presentation.date.today
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.loadList
import me.bookk.designsystem.convenience.resetListOnChange
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.resources.icon.calendar
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.GetAppointmentsForBusiness
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.ObservePushedScheduleDay
import me.bookk.feature.appointments.domain.api.ResumeOnlineBooking
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListDestinations.AppointmentDetails
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListDestinations.CreateAppointment
import kotlin.time.Clock
import kotlin.uuid.Uuid

class AppointmentListViewModel(
    private val observeCurrentBusiness: ObserveCurrentBusiness,
    private val getAppointmentsForBusiness: GetAppointmentsForBusiness,
    private val getAssignedAppointmentRequests: GetAssignedAppointmentRequests,
    private val observePushedScheduleDay: ObservePushedScheduleDay,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val resumeOnlineBooking: ResumeOnlineBooking,
    private val dateLocalizer: DateLocalizer,
    private val clock: Clock,
    stateFactory: AppointmentsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private val shortWeekdayFormat = dateLocalizer.forStyle(DateStyle.NARROW_WEEKDAY)

    private val appointmentsEmptyState = EmptyState(
        image = DesignSystem.images.empty,
        label = AppointmentsRes.strings.appointments_list_empty.desc(),
    )
    private val noPermissionState = EmptyState(
        image = DesignSystem.images.empty,
        label = AppointmentsRes.strings.appointments_no_permission.desc(),
    )

    val uiState: AppointmentListState = stateFactory.createAppointmentListState().setup()

    private var businessId = Uuid.random()
    private var business: CurrentBusiness? = null
    private val selectedDate = MutableStateFlow(LocalDate.today())

    init {
        observeAppointments()
        observeBusinessId()
        observeBusiness()
        observeAppointmentsKey()
        observeRequestCount()
        observePushedDay()
        observeOnlineBookingPause()
    }

    private fun currentBusiness(): Flow<CurrentBusiness> {
        return observeCurrentBusiness()
            .filterNotNull()
            .distinctUntilChanged()
    }

    private fun currentBusinessId(): Flow<Uuid> {
        return currentBusiness()
            .map { it.id }
            .distinctUntilChanged()
    }

    private fun observeAppointments() {
        combine(currentBusiness(), selectedDate, ::Pair)
            .flatMapLatest { (business, date) -> employeeAppointments(business, date) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderAppointments(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun employeeAppointments(
        business: CurrentBusiness,
        date: LocalDate,
    ): Flow<List<Appointment>> {
        if (!business.canViewAppointments) return flowOf(emptyList())
        val employeeId = business.employeeId ?: return flowOf(emptyList())
        return getAppointmentsForBusiness.flow(date, employeeId)
    }

    private fun renderAppointments(appointments: List<Appointment>) {
        if (appointments.isEmpty() && uiState.appointments.isInitialLoading) return
        mapItems(appointments)
    }

    private fun observeBusinessId() {
        currentBusinessId()
            .flowOn(DispatcherProvider.io)
            .safeOnEach {
                businessId = it
                refreshRequests(it)
            }
            .observe()
    }

    private fun observeBusiness() {
        currentBusiness()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { business = it }
            .observe()
    }

    private fun observeRequestCount() {
        currentBusinessId()
            .flatMapLatest { getAssignedAppointmentRequests.flow(it) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderRequestCount(it.size) }
            .observe()
    }

    private fun observePushedDay() {
        currentBusinessId()
            .flatMapLatest { id -> observePushedScheduleDay(id).map { date -> id to date } }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (id, date) -> showPushedDay(id, date) }
            .observe()
    }

    private fun showPushedDay(businessId: Uuid, date: LocalDate) {
        onNewDateSelected(date)
        observePushedScheduleDay.consume(businessId, date)
    }

    private fun observeOnlineBookingPause() {
        currentBusinessId()
            .flatMapLatest { getAppointmentSettings.flow(it) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderOnlineBookingPause(it) }
            .observe()
    }

    private fun renderOnlineBookingPause(settings: AppointmentSettings?) {
        uiState.isOnlineBookingPaused = settings?.onlineBookingPaused == true
        uiState.isResumeOnlineBookingVisible = settings?.permissions?.update == true
    }

    private fun resumeBooking() {
        val businessId = businessId
        launch(
            key = RESUME_ONLINE_BOOKING_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.resumeOnlineBooking.startLoading() },
            call = { resumeOnlineBooking(businessId) },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { uiState.resumeOnlineBooking.stopLoading() },
        )
    }

    private fun renderRequestCount(count: Int) {
        uiState.requestsButton.text =
            AppointmentsRes.strings.appointments_requests_count.format(count)
    }

    private fun observeAppointmentsKey() {
        combine(currentBusiness(), selectedDate, ::Pair)
            .flowOn(DispatcherProvider.io)
            .resetListOnChange(uiState.appointments)
            .safeOnEach { (business, date) -> loadAppointments(business, date) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun loadAppointments(business: CurrentBusiness, date: LocalDate) {
        uiState.renderActions(canCreateAppointments = business.canViewAppointments)
        if (!business.canViewAppointments) {
            showNoPermission()
            return
        }
        uiState.appointments.emptyState = appointmentsEmptyState
        loadList(
            listState = uiState.appointments,
            notifications = uiState.notifications,
            refreshState = uiState.refresh,
            onRefresh = weakVMClosure { it.refreshRequests(it.businessId) },
            call = { refreshEmployeeAppointments(business, date) },
        )
    }

    private fun showNoPermission() {
        uiState.appointments.emptyState = noPermissionState
        uiState.appointments.clear()
        uiState.appointments.isInitialLoading = false
        uiState.refresh.onRefresh = weakVMClosure { it.refreshRequests(it.businessId) }
    }

    private suspend fun refreshEmployeeAppointments(
        business: CurrentBusiness,
        date: LocalDate,
    ): List<Appointment> {
        val employeeId = business.employeeId ?: return emptyList()
        return getAppointmentsForBusiness.refresh(business.id, date, employeeId)
    }

    private fun refreshRequests(businessId: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.requestsButton.startLoading() },
            call = { getAssignedAppointmentRequests.refresh(businessId) },
            onError = { /* Silently ignore */ },
            onTerminate = { uiState.requestsButton.stopLoading() },
        )
    }

    private fun onNewDateSelected(date: LocalDate) {
        if (selectedDate.value == date) return
        uiState.datePicker.pickedDate = date
        selectedDate.value = date
        uiState.weeks = weeksAround(date)
    }

    private fun onWeekChange(weeks: Int) {
        onNewDateSelected(selectedDate.value.plus(weeks, DateTimeUnit.WEEK))
    }

    private fun weeksAround(date: LocalDate): WeekPages<DateInfo> {
        return WeekPages(
            previous = createDateInfoFrom(date.minus(1, DateTimeUnit.WEEK)),
            current = createDateInfoFrom(date),
            next = createDateInfoFrom(date.plus(1, DateTimeUnit.WEEK)),
        )
    }

    private fun createDateInfoFrom(date: LocalDate): List<DateInfo> {
        val startOfWeek = date.startOfWeek()
        val today = LocalDate.today()
        return DayOfWeek.entries.map {
            val weekDay = startOfWeek.plus(it.isoDayNumber - 1, DateTimeUnit.DAY)
            DateInfo(
                date = weekDay,
                str = shortWeekdayFormat.format(weekDay),
                isToday = weekDay == today,
                isSelected = weekDay == date,
            )
        }
    }

    private fun onNewAppointmentClick() {
        uiState.navigation.push(CreateAppointment(businessId))
    }

    private fun showRequestsScreen() {
        uiState.navigation.push(AppointmentListDestinations.Requests)
    }

    private fun onPickDateClick() {
        uiState.datePicker.isDatePickerVisible = true
    }

    private fun onAppointmentClick(appointment: Appointment) {
        uiState.navigation.push(
            AppointmentDetails(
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

    private fun mapItems(appointments: List<Appointment>) {
        val dateFormat = dateLocalizer.forStyle(DateStyle.SHORT)
        val items = appointments.sortedBy { it.date }.map { appointment ->
            AppointmentItemState(
                appointment = appointment,
                formatter = dateFormat,
                onItemClick = weakVMClosure { it.onAppointmentClick(appointment) },
            )
        }
        uiState.appointments.replace(items)
    }

    private fun AppointmentListState.renderActions(canCreateAppointments: Boolean) {
        val pickDate = appBar.action(
            contentDescription = AppointmentsRes.strings.appointments_pick_date.desc(),
            icon = ImageDesc.calendar,
            onClick = weakVMClosure { it.onPickDateClick() },
        )
        val newAppointment = appBar.action(
            contentDescription = DesignSystem.strings.action_new.desc(),
            icon = ImageDesc.add,
            onClick = weakVMClosure { it.onNewAppointmentClick() },
        )
        appBar.actions.replace(
            listOfNotNull(
                pickDate,
                newAppointment.takeIf {
                    canCreateAppointments
                },
            ),
        )
    }

    private fun AppointmentListState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_title.desc()
        renderActions(
            canCreateAppointments =
            observeCurrentBusiness.snapshot()?.canViewAppointments != false,
        )

        requestsButton.text = AppointmentsRes.strings.appointments_requests_count.format(0)
        requestsButton.onClick = weakVMClosure { it.showRequestsScreen() }

        onlineBookingPausedText = AppointmentsRes.strings.appointments_online_booking_paused.desc()
        resumeOnlineBooking.text = AppointmentsRes.strings.appointments_online_booking_resume.desc()
        resumeOnlineBooking.onClick = weakVMClosure { it.resumeBooking() }

        datePicker.pickedDate = LocalDate.today()
        weeks = weeksAround(LocalDate.today())
        onPreviousWeek = weakVMClosure { it.onWeekChange(-1) }
        onNextWeek = weakVMClosure { it.onWeekChange(1) }
        datePicker.onDatePicked = weakVMClosure { vm, date -> vm.onNewDateSelected(date) }
        appointments.emptyState = appointmentsEmptyState
    }

    private companion object {
        const val RESUME_ONLINE_BOOKING_KEY = "resumeOnlineBooking"
    }
}
