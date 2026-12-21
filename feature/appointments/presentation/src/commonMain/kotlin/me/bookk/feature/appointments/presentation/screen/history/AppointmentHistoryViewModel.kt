package me.bookk.feature.appointments.presentation.screen.history

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.listPager
import me.bookk.designsystem.uistate.FilterChipState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.designsystem.uistate.toggle
import me.bookk.feature.appointments.domain.api.GetAppointmentHistory
import me.bookk.feature.appointments.domain.api.GetClientSnapshot
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryFilter
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryQuery
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import me.bookk.feature.appointments.presentation.screen.details.UIAppointmentStatus
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryDestinations.AppointmentDetails
import org.koin.core.annotation.InjectedParam
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.Uuid

private typealias StatusOption = SimplePickerPresentation<AppointmentStatus>
private typealias PeriodOption = SimplePickerPresentation<HistoryPeriod>
private typealias EmployeeOption = SimplePickerPresentation<EmployeeSnapshot?>

class AppointmentHistoryViewModel(
    @InjectedParam private val args: AppointmentHistoryArgs,
    private val getAppointmentHistory: GetAppointmentHistory,
    private val observeCurrentBusiness: ObserveCurrentBusiness,
    private val observeBusinessEmployees: ObserveBusinessEmployees,
    private val getClientSnapshot: GetClientSnapshot,
    private val dateLocalizer: DateLocalizer,
    private val clock: Clock,
    stateFactory: AppointmentsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private val labels = HistoryFilterLabels(dateLocalizer)
    private val searchText = MutableStateFlow("")
    private val filter = MutableStateFlow(args.initialFilter())
    private var business: CurrentBusiness? = null

    val uiState: AppointmentHistoryState = stateFactory.createAppointmentHistoryState().setup()
    private val historyPages = listPager(
        listState = uiState.appointments,
        notifications = uiState.notifications,
        source = getAppointmentHistory,
        refreshState = uiState.refresh,
    )

    init {
        args.from?.let { onCustomStartPicked(it) }
        args.to?.let { onCustomEndPicked(it) }
        renderStatusChip()
        renderPeriodChip()
        renderClientChip(null)
        renderEmployees(emptyList())
        observeHistory()
        loadHistory()
        observeEmployees()
        observeBusiness()
        args.clientId?.let { loadClient(it) }
    }

    private fun observeHistory() {
        combine(searchText, filter) { search, filter -> query(search, filter) }
            .flatMapLatest { getAppointmentHistory.flow(it) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderHistory(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderHistory(appointments: List<Appointment>) {
        if (appointments.isEmpty() && uiState.appointments.isInitialLoading) return
        uiState.appointments.replace(mapToItems(appointments))
    }

    private fun loadHistory() {
        val search = searchText
            .map { it.trim().ifBlank { null } }
            .debounce { if (it == null) Duration.ZERO else SEARCH_DEBOUNCE }
            .distinctUntilChanged()
        combine(search, filter) { search, filter -> query(search, filter) }
            .distinctUntilChanged()
            .safeOnEach { historyPages.load(it) }
            .observe()
    }

    private fun query(search: String?, filter: AppointmentHistoryFilter): AppointmentHistoryQuery {
        return AppointmentHistoryQuery(args.businessId, search, filter)
    }

    private fun applyFilter(applied: AppointmentHistoryFilter) {
        filter.value = applied
        uiState.appointments.emptyState = emptyState(applied)
    }

    private fun emptyState(applied: AppointmentHistoryFilter): EmptyState {
        val label = if (applied.isEmpty) {
            AppointmentsRes.strings.appointments_history_empty
        } else {
            AppointmentsRes.strings.appointments_history_filtered_empty
        }
        return EmptyState(image = DesignSystem.images.empty, label = label.desc())
    }

    private fun FilterChipState.render(label: StringDesc, active: Boolean) {
        text = label
        isApplied = active
    }

    private fun openStatusPicker() {
        val picker = uiState.statusFilter.picker
        picker.replaceSelected(picker.options.filter { it.domain in filter.value.statuses })
        picker.isPickerVisible = true
    }

    private fun onStatusesApplied() {
        uiState.statusFilter.picker.isPickerVisible = false
        applyStatuses(uiState.statusFilter.picker.selectedItems.map { it.domain }.toSet())
    }

    private fun applyStatuses(statuses: Set<AppointmentStatus>) {
        applyFilter(filter.value.copy(statuses = statuses))
        renderStatusChip()
    }

    private fun renderStatusChip() {
        val statuses = filter.value.statuses
        uiState.statusFilter.chip.render(labels.status(statuses), statuses.isNotEmpty())
    }

    private fun statusOption(status: AppointmentStatus): StatusOption {
        return SimplePickerPresentation(status.name, UIAppointmentStatus(status).label, status)
    }

    private fun onPeriodPicked(picked: PeriodOption) {
        if (picked.domain == HistoryPeriod.CUSTOM) {
            uiState.periodFilter.customRange.isPickerVisible = true
        } else {
            val range = picked.domain.range(today())
            applyPeriod(picked, range?.start, range?.endInclusive)
        }
    }

    private fun applyPeriod(picked: PeriodOption, from: LocalDate?, to: LocalDate?) {
        uiState.periodFilter.picker.selectedItem = picked
        applyFilter(filter.value.copy(from = from, to = to))
        renderPeriodChip()
    }

    private fun renderPeriodChip() {
        val period = uiState.periodFilter.picker.selectedItem?.domain ?: HistoryPeriod.ALL_TIME
        uiState.periodFilter.chip.render(
            labels.period(period, filter.value),
            period != HistoryPeriod.ALL_TIME,
        )
    }

    private fun periodOption(period: HistoryPeriod): PeriodOption {
        return SimplePickerPresentation(period.name, period.label.desc(), period)
    }

    private fun today(): LocalDate {
        return clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }

    private fun onCustomStartPicked(date: LocalDate) {
        uiState.periodFilter.customRange.startDate.apply {
            datePicker.pickedDate = date
            textField.text = dateLocalizer.forStyle(DateStyle.SHORT).format(date)
        }
        uiState.periodFilter.customRange.endDate.datePicker.minDate = date
    }

    private fun onCustomEndPicked(date: LocalDate) {
        uiState.periodFilter.customRange.endDate.apply {
            datePicker.pickedDate = date
            textField.text = dateLocalizer.forStyle(DateStyle.SHORT).format(date)
        }
        uiState.periodFilter.customRange.startDate.datePicker.maxDate = date
    }

    private fun onCustomPeriodSelected() {
        val from = uiState.periodFilter.customRange.startDate.datePicker.pickedDate ?: return
        val to = uiState.periodFilter.customRange.endDate.datePicker.pickedDate ?: return
        applyPeriod(periodOption(HistoryPeriod.CUSTOM), from, to)
    }

    private fun loadClient(clientId: Uuid) {
        launch(
            key = CLIENT_KEY,
            launchIn = DispatcherProvider.io,
            call = { getClientSnapshot(clientId) },
            onComplete = {
                applyFilter(filter.value.copy(clientId = clientId))
                renderClientChip(it.fullName)
            },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun onClientPicked(clientId: Uuid) {
        uiState.clientFilter.isPickerVisible = false
        loadClient(clientId)
    }

    private fun onClientCleared() {
        applyFilter(filter.value.copy(clientId = null))
        renderClientChip(null)
    }

    private fun renderClientChip(name: String?) {
        uiState.clientFilter.chip.render(
            labels.named(name, AppointmentsRes.strings.appointments_history_filter_client.desc()),
            filter.value.clientId != null,
        )
    }

    private fun observeEmployees() {
        combine(observeCurrentBusiness(), observeBusinessEmployees()) { business, employees ->
            if (business?.canViewEmployees == true) employees else emptyList()
        }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderEmployees(it) }
            .observe()
    }

    private fun observeBusiness() {
        observeCurrentBusiness()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { business = it }
            .observe()
    }

    private fun renderEmployees(employees: List<EmployeeSnapshot>) {
        val options = listOf(allEmployeesOption()) + employees.map { employeeOption(it) }
        val picker = uiState.employeeFilter.picker
        picker.replaceOptions(options)
        picker.selectedItem = options.firstOrNull { it.domain?.id == filter.value.employeeId }
        uiState.employeeFilter.chip.isVisible = employees.size > 1
        renderEmployeeChip()
    }

    private fun onEmployeePicked(picked: EmployeeOption) {
        uiState.employeeFilter.picker.selectedItem = picked
        applyFilter(filter.value.copy(employeeId = picked.domain?.id))
        renderEmployeeChip()
    }

    private fun renderEmployeeChip() {
        uiState.employeeFilter.chip.render(
            labels.named(
                uiState.employeeFilter.picker.selectedItem?.domain?.fullName,
                AppointmentsRes.strings.appointments_history_filter_employee.desc(),
            ),
            filter.value.employeeId != null,
        )
    }

    private fun allEmployeesOption(): EmployeeOption {
        return SimplePickerPresentation(
            ALL_EMPLOYEES,
            AppointmentsRes.strings.appointments_history_all_employees.desc(),
            null,
        )
    }

    private fun employeeOption(employee: EmployeeSnapshot): EmployeeOption {
        return SimplePickerPresentation(employee.id.toString(), employee.fullName.desc(), employee)
    }

    private fun onSearchQueryChanged(query: String) {
        uiState.searchField.text = query
        searchText.update { query }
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

    private fun mapToItems(appointments: List<Appointment>): List<AppointmentHistoryItemState> {
        val dateFormat = dateLocalizer.forStyle(DateStyle.SHORT)
        return appointments.map { appointment ->
            AppointmentHistoryItemState(
                appointment = appointment,
                formatter = dateFormat,
                onItemClick = weakVMClosure { it.onAppointmentClick(appointment) },
            )
        }
    }

    private fun AppointmentHistoryState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_history_title.desc()
        appBar.onBackClick =
            weakVMClosure { it.uiState.navigation.push(AppointmentHistoryDestinations.Back) }
        searchField.placeholder = DesignSystem.strings.action_search.desc()
        searchField.onTextChanged = weakVMClosure { vm, value -> vm.onSearchQueryChanged(value) }
        appointments.emptyState = emptyState(filter.value)
        setupStatusFilter()
        setupPeriodFilter()
        setupClientFilter()
        setupEmployeeFilter()
    }

    private fun AppointmentHistoryState.setupStatusFilter() {
        statusFilter.chip.onClick = weakVMClosure { it.openStatusPicker() }
        statusFilter.chip.onClear = weakVMClosure { it.applyStatuses(emptySet()) }
        statusFilter.picker.apply {
            pickerTitle = AppointmentsRes.strings.appointments_history_filter_status.desc()
            replaceOptions(AppointmentStatus.entries.map { statusOption(it) })
            onItemToggled = weakVMClosure { vm, option: StatusOption ->
                vm.uiState.statusFilter.picker.toggle(option)
            }
            applyButton.text = AppointmentsRes.strings.appointments_history_filter_apply.desc()
            applyButton.onClick = weakVMClosure { it.onStatusesApplied() }
            resetButton.text = AppointmentsRes.strings.appointments_history_filter_reset.desc()
            resetButton.onClick =
                weakVMClosure { it.uiState.statusFilter.picker.replaceSelected(emptyList()) }
        }
    }

    private fun AppointmentHistoryState.setupPeriodFilter() {
        periodFilter.chip.onClick =
            weakVMClosure { it.uiState.periodFilter.picker.isPickerVisible = true }
        periodFilter.chip.onClear =
            weakVMClosure { it.applyPeriod(it.periodOption(HistoryPeriod.ALL_TIME), null, null) }
        periodFilter.picker.apply {
            pickerTitle = AppointmentsRes.strings.appointments_history_filter_period.desc()
            replaceOptions(HistoryPeriod.entries.map { periodOption(it) })
            selectedItem = periodOption(args.initialPeriod())
            onItemPicked = weakVMClosure { vm, option: PeriodOption? ->
                option?.let { vm.onPeriodPicked(it) }
            }
        }
        periodFilter.customRange.apply {
            title = AppointmentsRes.strings.appointments_history_custom_period_title.desc()
            startDate.textField.label = DesignSystem.strings.common_from.desc()
            endDate.textField.label = DesignSystem.strings.common_to.desc()
            startDate.datePicker.onDatePicked =
                weakVMClosure { vm, date: LocalDate -> vm.onCustomStartPicked(date) }
            endDate.datePicker.onDatePicked =
                weakVMClosure { vm, date: LocalDate -> vm.onCustomEndPicked(date) }
            onDateRangeSelected = weakVMClosure { it.onCustomPeriodSelected() }
        }
    }

    private fun AppointmentHistoryState.setupClientFilter() {
        clientFilter.chip.onClick = weakVMClosure { it.uiState.clientFilter.isPickerVisible = true }
        clientFilter.chip.onClear = weakVMClosure { it.onClientCleared() }
        clientFilter.onClientPicked = weakVMClosure { vm, clientId -> vm.onClientPicked(clientId) }
    }

    private fun AppointmentHistoryState.setupEmployeeFilter() {
        employeeFilter.chip.isVisible = false
        employeeFilter.chip.onClick =
            weakVMClosure { it.uiState.employeeFilter.picker.isPickerVisible = true }
        employeeFilter.chip.onClear = weakVMClosure { it.onEmployeePicked(it.allEmployeesOption()) }
        employeeFilter.picker.pickerTitle =
            AppointmentsRes.strings.appointments_history_filter_employee.desc()
        employeeFilter.picker.onItemPicked = weakVMClosure { vm, option: EmployeeOption? ->
            option?.let { vm.onEmployeePicked(it) }
        }
    }

    private companion object {
        val SEARCH_DEBOUNCE = 500.milliseconds
        const val CLIENT_KEY = "client"
        const val ALL_EMPLOYEES = "ALL_EMPLOYEES"
    }
}

private fun AppointmentHistoryArgs.initialFilter(): AppointmentHistoryFilter {
    val statuses = if (unresolvedOnly) setOf(AppointmentStatus.UNRESOLVED) else emptySet()
    return AppointmentHistoryFilter(clientId = clientId, statuses = statuses, from = from, to = to)
}

private fun AppointmentHistoryArgs.initialPeriod(): HistoryPeriod {
    return if (from == null && to == null) HistoryPeriod.ALL_TIME else HistoryPeriod.CUSTOM
}
