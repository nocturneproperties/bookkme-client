package me.bookk.feature.employees.presentation.screen.edit

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.withIndex
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.employees.resources.EmployeesRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.dashOnBlank
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.error.PresentationNotification.GlobalMessage
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.refreshErrorBanner
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.replacePicked
import me.bookk.designsystem.uistate.schedule.DayOffPeriod
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayNotice
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayPeriod
import me.bookk.designsystem.uistate.schedule.ScheduleBinder
import me.bookk.designsystem.uistate.schedule.WeekSchedule
import me.bookk.designsystem.uistate.schedule.WeekdaySchedule
import me.bookk.designsystem.uistate.schedule.WorkingHours
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.designsystem.uistate.unpick
import me.bookk.designsystem.uistate.validate
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.BusinessResource
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.CanEditEmployees
import me.bookk.feature.employees.domain.api.GetAssignableServices
import me.bookk.feature.employees.domain.api.GetEmployee
import me.bookk.feature.employees.domain.api.IsBusinessOwner
import me.bookk.feature.employees.domain.api.ObserveBusinessSchedule
import me.bookk.feature.employees.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.employees.domain.api.SetEmployeeSuspension
import me.bookk.feature.employees.domain.api.UpdateEmployee
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.presentation.EmployeesStateFactory
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class EditEmployeeViewModel(
    @InjectedParam private val employeeId: Uuid,
    @InjectedParam private val name: String,
    private val getEmployee: GetEmployee,
    private val observeCurrentBusinessId: ObserveCurrentBusinessId,
    private val getAssignableServices: GetAssignableServices,
    private val isBusinessOwner: IsBusinessOwner,
    private val canEditEmployees: CanEditEmployees,
    private val observeBusinessSchedule: ObserveBusinessSchedule,
    private val updateEmployee: UpdateEmployee,
    private val setEmployeeSuspension: SetEmployeeSuspension,
    private val device: DeviceFacade,
    private val stateFactory: EmployeesStateFactory,
    dateLocalizer: DateLocalizer,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: EditEmployeeState = stateFactory.createEditEmployeeState().setup()
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        isVisible = canEditEmployees.snapshot() == true,
        onClick = weakVMClosure { it.onSaveClick() },
    )
    private val scheduleBinder =
        ScheduleBinder(uiState.schedule, dateLocalizer, weakVMClosure { it.onScheduleChanged() })
    private val permissionStates: Map<BusinessResource, ResourcePermissionState> =
        createPermissionStates()
    private var referenceEmployee: Employee? = null
    private var canEdit = false
    private var businessSchedule: WorkingSchedule? = null

    init {
        uiState.permissions.replace(permissionStates.values.toList())
        observeServices()
        observeBusiness()
    }

    private fun EditEmployeeState.setup() = apply {
        appBar.size = TopBarSize.LARGE
        appBar.title = name.desc()
        appBar.onBackClick = weakVMClosure { it.onBackClick() }
        labelField.label = EmployeesRes.strings.employees_edit_label.desc()
        labelField.placeholder = EmployeesRes.strings.employees_edit_label_placeholder.desc()
        labelField.isVisible = false
        labelField.onTextChanged = weakVMClosure { vm, text -> vm.onLabelChanged(text) }
        suspension.isVisible = false
        suspension.onClick = weakVMClosure { it.onSuspensionClick() }
        services.pickerTitle = EmployeesRes.strings.employees_edit_services.desc()
        services.addItemText = EmployeesRes.strings.employees_edit_services_add.desc()
        services.placeholder = EmployeesRes.strings.employees_edit_services_empty.desc()
        services.pickerType = SingleSelectFieldState.PickerType.SCREEN
        onServicesPicked = weakVMClosure { vm, ids -> vm.onServicesPicked(ids) }
        services.onItemsRemoveRequested = weakVMClosure { vm, items -> vm.onServicesRemoved(items) }
        setupScheduleFollowing()
    }

    private fun EditEmployeeState.setupScheduleFollowing() {
        scheduleFollowing.textField.label =
            EmployeesRes.strings.employees_edit_schedule_following.desc()
        scheduleFollowing.pickerTitle =
            EmployeesRes.strings.employees_edit_schedule_following.desc()
        scheduleFollowing.replaceOptions(ScheduleFollowing.entries.map { it.toOption() })
        scheduleFollowing.onItemPicked = weakVMClosure { vm, option ->
            option?.let { vm.onScheduleFollowingPicked(it.domain) }
        }
    }

    private fun onBackClick() {
        if (hasUnsavedChanges()) {
            uiState.notifications.add(unsavedChangesConfirmation())
        } else {
            uiState.navigation.push(EditEmployeeDestinations.Back)
        }
    }

    private fun hasUnsavedChanges(): Boolean {
        return referenceEmployee?.let(::isChanged) == true
    }

    private fun unsavedChangesConfirmation(): PresentationNotification.Message {
        return PresentationNotification.Message(
            title = EmployeesRes.strings.employees_edit_unsaved_changes_title.desc(),
            message = EmployeesRes.strings.employees_edit_unsaved_changes_message.desc(),
            buttons = listOf(
                ButtonDescriptor(
                    text = EmployeesRes.strings.employees_edit_keep_editing.desc(),
                    actionType = ActionType.CANCEL,
                ),
                ButtonDescriptor(
                    text = EmployeesRes.strings.employees_edit_unsaved_changes_discard.desc(),
                    actionType = ActionType.NEGATIVE,
                    onClick = weakVMClosure {
                        it.uiState.navigation.push(EditEmployeeDestinations.Back)
                    },
                ),
            ),
        )
    }

    private fun createPermissionStates(): Map<BusinessResource, ResourcePermissionState> {
        return BusinessResource.entries.associateWith { resource ->
            stateFactory.createResourcePermissionState().apply {
                id = resource.name
                title = resource.title().desc()
                canView.text = EmployeesRes.strings.employees_edit_permission_view.desc()
                canUpdate.text = EmployeesRes.strings.employees_edit_permission_update.desc()
                canDelete.text = EmployeesRes.strings.employees_edit_permission_delete.desc()
                canView.onCheckedChange = weakVMClosure { vm, isChecked ->
                    vm.onPermissionChanged(resource) { it.setView(isChecked) }
                }
                canUpdate.onCheckedChange = weakVMClosure { vm, isChecked ->
                    vm.onPermissionChanged(resource) { it.setUpdate(isChecked) }
                }
                canDelete.onCheckedChange = weakVMClosure { vm, isChecked ->
                    vm.onPermissionChanged(resource) { it.setDelete(isChecked) }
                }
            }
        }
    }

    private fun observeServices() {
        getAssignableServices
            .flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { services ->
                uiState.services.replaceOptions(services.map(::EmployeeServicePresentation))
            }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun observeBusiness() {
        observeCurrentBusinessId()
            .filterNotNull()
            .distinctUntilChanged()
            .withIndex()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (index, businessId) ->
                if (index == 0) showEmployee(businessId) else leaveEmployee()
            }
            .observe()
    }

    private fun leaveEmployee() {
        uiState.isContentVisible = false
        uiState.navigation.push(EditEmployeeDestinations.Back)
    }

    private fun showEmployee(businessId: Uuid) {
        observeEmployee()
        observeBusinessHours(businessId)
        refreshEmployee(businessId)
    }

    private fun observeBusinessHours(businessId: Uuid) {
        observeBusinessSchedule(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderBusinessSchedule(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderBusinessSchedule(schedule: WorkingSchedule?) {
        businessSchedule = schedule
        renderExtraWorkDayNotices()
    }

    private fun renderExtraWorkDayNotices() {
        scheduleBinder.extraWorkDayNotices = scheduleBinder.snapshot().toWorkingSchedule()
            .extraWorkDays
            .mapNotNull { day -> bookingNotice(day)?.let { day.date to it } }
            .toMap()
    }

    private fun bookingNotice(day: ExtraWorkDay): ExtraWorkDayNotice? {
        val business = businessSchedule ?: return null
        if (pickedFollowing() == ScheduleFollowing.FULL) return null

        val businessHours = business.workingTimeOn(day.date)
        return when {
            businessHours.isEmpty() -> {
                ExtraWorkDayNotice(
                    EmployeesRes.strings.employees_edit_extra_work_day_business_closed.desc(),
                )
            }

            day.workingTime.any { !it.isWithin(businessHours) } -> {
                ExtraWorkDayNotice(
                    EmployeesRes.strings.employees_edit_extra_work_day_outside_business_hours
                        .desc(),
                )
            }

            else -> {
                null
            }
        }
    }

    private fun pickedFollowing(): ScheduleFollowing? {
        return uiState.scheduleFollowing.selectedItem?.domain
    }

    private fun onScheduleChanged() {
        renderExtraWorkDayNotices()
        invalidateSaveState()
    }

    private fun observeEmployee() {
        getEmployee.flow(employeeId)
            .filterNotNull()
            .map { accessOf(it) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderStoredEmployee(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private suspend fun accessOf(employee: Employee): EmployeeAccess {
        return EmployeeAccess(
            employee = employee,
            isOwner = isBusinessOwner(employee.userId, employee.businessId),
            canEdit = canEditEmployees(employee.businessId),
            canManagePermissions = isBusinessOwner(employee.businessId),
        )
    }

    private fun renderStoredEmployee(access: EmployeeAccess) {
        val hasUnsavedChanges = hasUnsavedChanges()
        renderAccess(access)
        if (!hasUnsavedChanges) renderEmployee(access.employee)
    }

    private fun refreshEmployee(businessId: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.bannerError = uiState.bannerError?.retrying() },
            call = {
                getEmployee.refresh(businessId, employeeId)
                getAssignableServices.refresh(businessId)
            },
            onComplete = { uiState.bannerError = null },
            onError = { handleLoadError(it, businessId) },
        )
    }

    private fun handleLoadError(error: Throwable, businessId: Uuid) {
        when (error) {
            is GetEmployee.Error.NotFound -> {
                uiState.notifications.add(
                    GlobalMessage(
                        text = EmployeesRes.strings.employees_edit_removed.desc(),
                        state = GlobalMessage.State.ERROR,
                    ),
                )
                uiState.navigation.push(EditEmployeeDestinations.Back)
            }

            else -> {
                uiState.bannerError = refreshErrorBanner(
                    error = error,
                    notifications = uiState.notifications,
                    retry = weakVMClosure { it.refreshEmployee(businessId) },
                )
            }
        }
    }

    private class EmployeeAccess(
        val employee: Employee,
        val isOwner: Boolean,
        val canEdit: Boolean,
        val canManagePermissions: Boolean,
    )

    private fun renderAccess(access: EmployeeAccess) {
        canEdit = access.canEdit
        save.isVisible = access.canEdit
        uiState.labelField.readOnly = !access.canEdit
        uiState.services.isEditable = access.canEdit
        scheduleBinder.isEditable = access.canEdit
        uiState.scheduleFollowing.textField.enabled = access.canEdit
        val isPermissionsEditable = access.canManagePermissions && !access.isOwner
        uiState.isPermissionsVisible = isPermissionsEditable
        uiState.suspension.isVisible = isPermissionsEditable
        uiState.permissionsHint = if (isPermissionsEditable) {
            null
        } else {
            EmployeesRes.strings.employees_edit_permissions_owner_hint.desc()
        }
    }

    private fun renderEmployee(employee: Employee) {
        referenceEmployee = employee
        uiState.appBar.title = employee.fullName.desc()
        uiState.contacts.replace(
            listOf(
                InfoLine(
                    title = EmployeesRes.strings.employees_edit_phone,
                    value = employee.phone.dashOnBlank(),
                    onClick = weakVMClosure { vm -> employee.phone?.let { vm.device.dial(it) } },
                ),
                InfoLine(
                    title = EmployeesRes.strings.employees_edit_email,
                    value = employee.email.dashOnBlank(),
                    onClick = weakVMClosure { vm -> employee.email?.let { vm.device.mail(it) } },
                ),
            ),
        )
        renderLabel(employee.label)
        uiState.services.replacePicked(employee.services.map(::EmployeeServicePresentation))
        scheduleBinder.render(employee.schedule.toWeekSchedule())
        renderScheduleFollowing(employee.scheduleFollowing)
        permissionStates.forEach { (resource, state) ->
            state.render(employee.permissions.of(resource))
        }
        renderSuspension(employee)
        invalidateSaveState()
        uiState.isContentVisible = true
    }

    private fun renderScheduleFollowing(following: ScheduleFollowing) {
        val option = following.toOption()
        uiState.scheduleFollowing.selectedItem = option
        uiState.scheduleFollowing.textField.updateText(option.displayName)
        uiState.scheduleFollowing.textField.supportingTextRes = following.note()?.desc()
        uiState.schedule.isWeeklyHoursVisible = following == ScheduleFollowing.OWN
        uiState.schedule.extraWorkDays.notes = following.extraWorkDayNotes().map { it.desc() }
        scheduleBinder.areDatesEditable = following != ScheduleFollowing.FULL
        renderExtraWorkDayNotices()
    }

    private fun ScheduleFollowing.extraWorkDayNotes(): List<StringResource> {
        return when (this) {
            ScheduleFollowing.OWN -> {
                listOf(
                    DesignSystem.strings.schedule_extra_work_days_note,
                    EmployeesRes.strings.employees_edit_extra_work_days_note,
                )
            }

            ScheduleFollowing.WORKING_WEEK -> {
                listOf(
                    DesignSystem.strings.schedule_extra_work_days_note,
                    EmployeesRes.strings.employees_edit_extra_work_days_note,
                    EmployeesRes.strings.employees_edit_extra_work_days_working_week_note,
                )
            }

            ScheduleFollowing.FULL -> {
                emptyList()
            }
        }
    }

    private fun ScheduleFollowing.toOption(): SimplePickerPresentation<ScheduleFollowing> {
        return SimplePickerPresentation(
            pickerItemId = name,
            displayName = title().desc(),
            domain = this,
            subtitle = description().desc(),
        )
    }

    private fun ScheduleFollowing.title(): StringResource {
        return when (this) {
            ScheduleFollowing.OWN -> {
                EmployeesRes.strings.employees_edit_schedule_following_own
            }

            ScheduleFollowing.WORKING_WEEK -> {
                EmployeesRes.strings.employees_edit_schedule_following_working_week
            }

            ScheduleFollowing.FULL -> {
                EmployeesRes.strings.employees_edit_schedule_following_full
            }
        }
    }

    private fun ScheduleFollowing.description(): StringResource {
        return when (this) {
            ScheduleFollowing.OWN -> {
                EmployeesRes.strings.employees_edit_schedule_following_own_description
            }

            ScheduleFollowing.WORKING_WEEK -> {
                EmployeesRes.strings.employees_edit_schedule_following_working_week_description
            }

            ScheduleFollowing.FULL -> {
                EmployeesRes.strings.employees_edit_schedule_following_full_description
            }
        }
    }

    private fun ScheduleFollowing.note(): StringResource? {
        return when (this) {
            ScheduleFollowing.OWN -> {
                null
            }

            ScheduleFollowing.WORKING_WEEK -> {
                EmployeesRes.strings.employees_edit_schedule_following_working_week_note
            }

            ScheduleFollowing.FULL -> {
                EmployeesRes.strings.employees_edit_schedule_following_full_note
            }
        }
    }

    private fun renderLabel(label: String?) {
        uiState.labelField.text = label.orEmpty()
        uiState.labelField.isVisible = canEdit || !label.isNullOrBlank()
        uiState.labelField.clearError()
    }

    private fun onLabelChanged(text: String) {
        uiState.labelField.text = text
        uiState.labelField.validate(
            EmployeesRes.strings.employees_edit_label_too_long
                .format(Employee.LABEL_MAX_LENGTH)
                .takeIf { text.trim().length > Employee.LABEL_MAX_LENGTH },
        )
        invalidateSaveState()
    }

    private fun renderSuspension(employee: Employee) {
        uiState.suspension.text = if (employee.isSuspended) {
            EmployeesRes.strings.employees_edit_reinstate.desc()
        } else {
            EmployeesRes.strings.employees_edit_suspend.desc()
        }
    }

    private fun ResourcePermissionState.render(permission: ResourcePermission) {
        canView.isChecked = permission.view
        canUpdate.isChecked = permission.update
        canDelete.isChecked = permission.delete
    }

    private fun onScheduleFollowingPicked(following: ScheduleFollowing) {
        renderScheduleFollowing(following)
        invalidateSaveState()
    }

    private fun onServicesPicked(serviceIds: List<Uuid>) {
        uiState.services.keepPickedServices(serviceIds)
        invalidateSaveState()
    }

    private fun onServicesRemoved(items: List<EmployeeServicePresentation>) {
        uiState.services.unpick(items)
        invalidateSaveState()
    }

    private fun onPermissionChanged(
        resource: BusinessResource,
        change: (ResourcePermissionState) -> Unit,
    ) {
        change(permissionStates.getValue(resource))
        invalidateSaveState()
    }

    private fun ResourcePermissionState.setView(isChecked: Boolean) {
        canView.isChecked = isChecked
        if (!isChecked) setUpdate(false)
    }

    private fun ResourcePermissionState.setUpdate(isChecked: Boolean) {
        canUpdate.isChecked = isChecked
        if (isChecked) canView.isChecked = true else setDelete(false)
    }

    private fun ResourcePermissionState.setDelete(isChecked: Boolean) {
        canDelete.isChecked = isChecked
        if (isChecked) setUpdate(true)
    }

    private fun onSaveClick() {
        val employee = snapshotEmployee() ?: return
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = { updateEmployee(employee) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.notifications.add(
                    GlobalMessage(EmployeesRes.strings.employees_edit_updated.desc()),
                )
                uiState.navigation.push(EditEmployeeDestinations.Back)
            },
            onError = { uiState.notifications.add(it.saveErrorNotification()) },
            onTerminate = {
                save.stopLoading()
                invalidateSaveState()
            },
        )
    }

    private fun onSuspensionClick() {
        val employee = referenceEmployee ?: return
        val suspend = !employee.isSuspended
        uiState.notifications.add(
            PresentationNotification.Message(
                title = if (suspend) {
                    EmployeesRes.strings.employees_edit_suspend_dialog_title.desc()
                } else {
                    EmployeesRes.strings.employees_edit_reinstate_dialog_title.desc()
                },
                message = if (suspend) {
                    EmployeesRes.strings.employees_edit_suspend_dialog_message.format(
                        employee.fullName,
                    )
                } else {
                    EmployeesRes.strings.employees_edit_reinstate_dialog_message.format(
                        employee.fullName,
                    )
                },
                buttons = listOf(
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_cancel.desc(),
                        actionType = ActionType.CANCEL,
                    ),
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_confirm.desc(),
                        actionType = if (suspend) ActionType.NEGATIVE else ActionType.POSITIVE,
                        onClick = weakVMClosure { it.setSuspension(employee, suspend) },
                    ),
                ),
            ),
        )
    }

    private fun setSuspension(employee: Employee, suspend: Boolean) {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.suspension.startLoading() },
            call = { setEmployeeSuspension(employee.businessId, employee.id, suspend) },
            onComplete = { updated ->
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                referenceEmployee = referenceEmployee?.copy(suspendedAt = updated.suspendedAt)
                renderSuspension(updated)
                uiState.notifications.add(GlobalMessage(updated.suspensionChangedMessage().desc()))
            },
            onError = { uiState.notifications.add(it.suspensionErrorNotification()) },
            onTerminate = { uiState.suspension.stopLoading() },
        )
    }

    private fun Employee.suspensionChangedMessage(): StringResource {
        return if (isSuspended) {
            EmployeesRes.strings.employees_edit_suspended
        } else {
            EmployeesRes.strings.employees_edit_reinstated
        }
    }

    private fun Throwable.suspensionErrorNotification(): PresentationNotification {
        val message = when (this) {
            is SetEmployeeSuspension.Error.OwnerSuspensionNotAllowed -> {
                EmployeesRes.strings.employees_edit_error_owner_suspension
            }

            is SetEmployeeSuspension.Error.EmployeesLimitReached -> {
                EmployeesRes.strings.employees_edit_error_employees_limit
            }

            else -> {
                return notification()
            }
        }
        return PresentationNotification.Message.simple(message.desc())
    }

    private fun Throwable.saveErrorNotification(): PresentationNotification {
        val message = when (this) {
            is UpdateEmployee.Error.ValidationError -> {
                EmployeesRes.strings.employees_edit_error_validation
            }

            is UpdateEmployee.Error.ActiveDayWithoutWorkHours -> {
                EmployeesRes.strings.employees_edit_error_active_day_without_work_hours
            }

            is UpdateEmployee.Error.EmptyWorkHourRange -> {
                EmployeesRes.strings.employees_edit_error_empty_work_hour_range
            }

            is UpdateEmployee.Error.InvalidDayOffRange -> {
                EmployeesRes.strings.employees_edit_error_invalid_day_off_range
            }

            is UpdateEmployee.Error.ScheduleFollowsBusiness -> {
                EmployeesRes.strings.employees_edit_error_schedule_follows_business
            }

            is UpdateEmployee.Error.ExtraWorkDayWithoutWorkHours -> {
                DesignSystem.strings.schedule_extra_work_day_error_no_hours
            }

            is UpdateEmployee.Error.ExtraWorkDayInPast -> {
                DesignSystem.strings.schedule_extra_work_day_error_in_past
            }

            is UpdateEmployee.Error.DuplicateExtraWorkDay -> {
                DesignSystem.strings.schedule_extra_work_day_duplicate
            }

            is UpdateEmployee.Error.ExtraWorkDaysLimitReached -> {
                DesignSystem.strings.schedule_extra_work_days_error_limit
            }

            is UpdateEmployee.Error.InsufficientGrant -> {
                EmployeesRes.strings.employees_edit_error_insufficient_grant
            }

            else -> {
                return notification()
            }
        }
        return PresentationNotification.Message.simple(message.desc())
    }

    private fun snapshotEmployee(): Employee? {
        val reference = referenceEmployee ?: return null
        return reference.copy(
            label = editedLabel(),
            services = uiState.services.selectedItems.map { it.item.service },
            schedule = scheduleBinder.snapshot().toWorkingSchedule(),
            permissions = snapshotPermissions(),
            scheduleFollowing = pickedFollowing() ?: reference.scheduleFollowing,
        )
    }

    private fun snapshotPermissions(): BusinessPermissions {
        return BusinessPermissions(
            business = permissionStates.getValue(BusinessResource.BUSINESS).toDomain(),
            employees = permissionStates.getValue(BusinessResource.EMPLOYEES).toDomain(),
            clients = permissionStates.getValue(BusinessResource.CLIENTS).toDomain(),
            services = permissionStates.getValue(BusinessResource.SERVICES).toDomain(),
            appointments = permissionStates.getValue(BusinessResource.APPOINTMENTS).toDomain(),
        )
    }

    private fun ResourcePermissionState.toDomain(): ResourcePermission {
        return ResourcePermission(
            view = canView.isChecked,
            update = canUpdate.isChecked,
            delete = canDelete.isChecked,
        )
    }

    private fun invalidateSaveState() {
        val reference = referenceEmployee
        save.isEnabled = reference != null &&
            uiState.labelField.isValid &&
            isChanged(reference)
    }

    private fun isChanged(reference: Employee): Boolean {
        return editedLabel() != reference.label ||
            uiState.services.selectedItems.map { it.item.service.id }.toSet() !=
            reference.services.map { it.id }.toSet() ||
            scheduleBinder.snapshot() != reference.schedule.toWeekSchedule() ||
            snapshotPermissions() != reference.permissions ||
            pickedFollowing() != reference.scheduleFollowing
    }

    private fun editedLabel(): String? {
        return uiState.labelField.text.trim().ifEmpty { null }
    }

    private fun BusinessPermissions.of(resource: BusinessResource): ResourcePermission {
        return when (resource) {
            BusinessResource.BUSINESS -> business
            BusinessResource.EMPLOYEES -> employees
            BusinessResource.CLIENTS -> clients
            BusinessResource.SERVICES -> services
            BusinessResource.APPOINTMENTS -> appointments
        }
    }

    private fun BusinessResource.title(): StringResource {
        return when (this) {
            BusinessResource.BUSINESS -> {
                EmployeesRes.strings.employees_edit_permission_business
            }

            BusinessResource.EMPLOYEES -> {
                EmployeesRes.strings.employees_edit_permission_employees
            }

            BusinessResource.CLIENTS -> {
                EmployeesRes.strings.employees_edit_permission_clients
            }

            BusinessResource.SERVICES -> {
                EmployeesRes.strings.employees_edit_permission_services
            }

            BusinessResource.APPOINTMENTS -> {
                EmployeesRes.strings.employees_edit_permission_appointments
            }
        }
    }

    private fun WorkingSchedule.toWeekSchedule(): WeekSchedule {
        return WeekSchedule(
            days =
            listOf(monday, tuesday, wednesday, thursday, friday, saturday, sunday).map { day ->
                WeekdaySchedule(
                    dayOfWeek = day.dayOfWeek,
                    isActive = day.isActive,
                    workingHours = day.workingTime.map { WorkingHours(it.from, it.to) },
                )
            },
            dayOffs = dayOffs.map { DayOffPeriod(it.start, it.end) },
            extraWorkDays = extraWorkDays.sortedBy { it.date }.map { day ->
                ExtraWorkDayPeriod(day.date, day.workingTime.map { WorkingHours(it.from, it.to) })
            },
        )
    }

    private fun WeekSchedule.toWorkingSchedule(): WorkingSchedule {
        return WorkingSchedule(
            days = days.associate { day ->
                day.dayOfWeek to
                    DayOfWeekSchedule(
                        dayOfWeek = day.dayOfWeek,
                        workingTime = day.workingHours.map { WorkHour(it.from, it.to) },
                        isActive = day.isActive,
                    )
            },
            dayOffs = dayOffs.map { DayOffRange(it.start, it.end) },
            extraWorkDays = extraWorkDays.map { day ->
                ExtraWorkDay(day.date, day.workingHours.map { WorkHour(it.from, it.to) })
            },
        )
    }
}
