package me.bookk.feature.services.presentation.service.edit

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.flowOn
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.deleteConfirmation
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.pick
import me.bookk.designsystem.uistate.replacePicked
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.designsystem.uistate.unpick
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.entity.ServicesPermissions
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.service.DeleteService
import me.bookk.feature.services.domain.api.service.EditService
import me.bookk.feature.services.domain.api.service.GetService
import me.bookk.feature.services.domain.api.service.GetServiceEmployees
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee
import me.bookk.feature.services.presentation.ServicesStateFactory
import me.bookk.feature.services.presentation.service.ServiceEmployeeOption
import me.bookk.feature.services.presentation.service.ServiceGroupOption
import me.bookk.feature.services.presentation.service.edit.EditServiceDestination.Back
import me.bookk.feature.services.presentation.service.serviceVisibilityHint
import me.bookk.feature.services.presentation.service.toDurationInput
import me.bookk.feature.services.presentation.service.toPriceInput
import org.koin.core.annotation.InjectedParam
import kotlin.properties.Delegates.notNull
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class EditServiceViewModel(
    @InjectedParam private val serviceId: Uuid,
    private val getService: GetService,
    private val editService: EditService,
    private val deleteService: DeleteService,
    private val getServiceGroups: GetServiceGroups,
    private val getServicesPermissions: GetServicesPermissions,
    private val getServiceEmployees: GetServiceEmployees,
    stateFactory: ServicesStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: EditServiceState = stateFactory.createEditServiceState().setup()
    private val submit: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onSubmit() },
    )
    private var service: Service by notNull()
    private var prefilledIds: Set<Uuid> = emptySet()

    init {
        getServicesPermissions.snapshot()?.let { renderPermissions(it) }
        observeGroups()
        loadService()
    }

    private fun observeGroups() {
        getServiceGroups.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { groups -> uiState.group.replaceOptions(groups.map(::ServiceGroupOption)) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun loadService() {
        launch(
            launchIn = DispatcherProvider.io,
            call = {
                val service = getService(serviceId)
                service to getServicesPermissions(service.businessId)
            },
            onComplete = { (service, permissions) ->
                renderService(service)
                renderPermissions(permissions)
                refreshGroups(service.businessId)
                observeEmployees(service.businessId)
                refreshEmployees(service.businessId)
            },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun refreshGroups(businessId: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getServiceGroups.refresh(businessId) },
            onError = { handleError(it) },
        )
    }

    private fun observeEmployees(businessId: Uuid) {
        getServiceEmployees.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderEmployees(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun refreshEmployees(businessId: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getServiceEmployees.refresh(businessId) },
            onError = { handleError(it) },
        )
    }

    private fun renderEmployees(employees: List<ServiceEmployee>) {
        val options = employees.filter { it.isPickable }.map(::ServiceEmployeeOption)
        uiState.employees.replaceOptions(options)
        uiState.employees.isVisible = options.isNotEmpty()
        prefillProviders(employees)
    }

    private fun prefillProviders(employees: List<ServiceEmployee>) {
        val providers = employees.filter { serviceId in it.serviceIds }
        if (!uiState.employees.isFirstPickHappened && providers.isNotEmpty()) {
            prefilledIds = providers.map { it.id }.toSet()
            uiState.employees.replacePicked(
                providers.filter { it.isPickable }.map(::ServiceEmployeeOption),
            )
        }
    }

    private fun employeeIdsToSave(): Set<Uuid>? {
        val pickableIds = uiState.employees.options.map { it.domain.id }.toSet()
        val lockedIds = prefilledIds - pickableIds
        val pickedIds = uiState.employees.selectedItems.map { it.item.domain.id }.toSet()
        return (lockedIds + pickedIds).takeIf { it != prefilledIds }
    }

    private fun renderService(service: Service) {
        this.service = service
        onGroupSelected(ServiceGroupOption(service.group))
        onNameChanged(service.name)
        onDurationChanged(service.duration.inWholeMinutes.toString())
        onPriceChanged(service.price.valueToStringWithoutAmountSeparation())
        uiState.price.suffix = service.price.currency.symbol().desc()
        onAvailableChanged(service.isAvailable)
    }

    private fun renderPermissions(permissions: ServicesPermissions) {
        uiState.group.textField.enabled = permissions.canEdit
        uiState.name.enabled = permissions.canEdit
        uiState.duration.enabled = permissions.canEdit
        uiState.price.enabled = permissions.canEdit
        uiState.available.isEnabled = permissions.canEdit
        uiState.employees.isEditable = permissions.canEdit
        submit.isVisible = permissions.canEdit
        uiState.deleteButton.isVisible = permissions.canDelete
    }

    private fun onGroupSelected(group: ServiceGroupOption) {
        uiState.group.textField.updateText(group.displayName)
        uiState.group.selectedItem = group
        uiState.group.textField.isValid = true
        invalidateButton()
    }

    private fun onNameChanged(text: String) {
        uiState.name.text = text
        uiState.name.isValid = text.isNotBlank()
        invalidateButton()
    }

    private fun onDurationChanged(text: String) {
        uiState.duration.text = text.toDurationInput()
        uiState.duration.isValid = uiState.duration.text.isNotEmpty()
        invalidateButton()
    }

    private fun onPriceChanged(text: String) {
        uiState.price.text = text.toPriceInput()
        uiState.price.isValid = uiState.price.text.toDoubleOrNull() != null
        invalidateButton()
    }

    private fun onAvailableChanged(available: Boolean) {
        uiState.available.isChecked = available
        uiState.available.supportingTextRes = serviceVisibilityHint(available)
    }

    private fun onSubmit() {
        val group = uiState.group.selectedItem ?: return
        val edited = service.copy(
            group = group.domain,
            name = uiState.name.text,
            duration = uiState.duration.text.toInt().minutes,
            price = Money(uiState.price.text.toDouble(), service.price.currencyType),
            isAvailable = uiState.available.isChecked,
        )
        val employeeIds = employeeIdsToSave()
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { submit.startLoading() },
            call = { editService(edited, employeeIds) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(Back)
            },
            onError = { showSaveError(it) },
            onTerminate = {
                submit.stopLoading()
                invalidateButton()
            },
        )
    }

    private fun onDeleteClicked() {
        uiState.notifications.add(
            PresentationNotification.Message.deleteConfirmation(
                onConfirmed = weakVMClosure { it.onDeleteConfirmed() },
            ),
        )
    }

    private fun onDeleteConfirmed() {
        val service = service
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.deleteButton.startLoading() },
            call = { deleteService(service) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(Back)
            },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { uiState.deleteButton.stopLoading() },
        )
    }

    private fun showSaveError(error: Throwable) {
        val message = error.toServiceErrorMessage()
        if (message != null) {
            uiState.notifications.add(PresentationNotification.Message.simple(message.desc()))
        } else {
            uiState.notifications.add(error.notification())
        }
    }

    private fun Throwable.toServiceErrorMessage(): StringResource? {
        val strings = ServicesRes.strings
        return when (this) {
            is EditService.Error.NameAlreadyExists -> strings.services_name_exists_error
            is EditService.Error.InvalidName -> strings.services_invalid_name_error
            is EditService.Error.GroupNotFound -> strings.services_group_not_found_error
            is EditService.Error.InvalidPricePrecision -> strings.services_price_precision_error
            is EditService.Error.EmployeeNotFound -> strings.services_employee_not_found_error
            is EditService.Error.TooManyEmployees -> strings.services_too_many_employees_error
            else -> null
        }
    }

    private fun invalidateButton() {
        submit.isEnabled = uiState.group.selectedItem != null &&
            uiState.name.isValid &&
            uiState.duration.isValid &&
            uiState.price.isValid
    }

    private fun EditServiceState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = ServicesRes.strings.services_edit_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }

        group.textField.label = ServicesRes.strings.services_create_group.desc()
        group.textField.placeholder = ServicesRes.strings.services_create_group_placeholder.desc()
        group.textField.isValid = false
        group.pickerType = SingleSelectFieldState.PickerType.SCREEN
        group.pickerTitle = ServicesRes.strings.services_group_pick.desc()
        group.onItemPicked = weakVMClosure { vm, item -> item?.let { vm.onGroupSelected(it) } }

        name.label = ServicesRes.strings.services_create_name.desc()
        name.placeholder = ServicesRes.strings.services_create_name_placeholder.desc()
        name.inputType = InputType.TEXT
        name.isValid = false
        name.onTextChanged = weakVMClosure { vm, text -> vm.onNameChanged(text) }

        duration.label = ServicesRes.strings.services_create_duration.desc()
        duration.placeholder = ServicesRes.strings.services_create_duration_placeholder.desc()
        duration.suffix = DesignSystem.strings.common_min.desc()
        duration.inputType = InputType.DIGIT
        duration.isValid = false
        duration.onTextChanged = weakVMClosure { vm, text -> vm.onDurationChanged(text) }

        price.label = ServicesRes.strings.services_create_price.desc()
        price.placeholder = ServicesRes.strings.services_create_price_placeholder.desc()
        price.inputType = InputType.DECIMAL
        price.isValid = false
        price.onTextChanged = weakVMClosure { vm, text -> vm.onPriceChanged(text) }

        available.text = ServicesRes.strings.services_create_visible.desc()
        available.onCheckedChange = weakVMClosure { vm, checked -> vm.onAvailableChanged(checked) }

        employees.pickerTitle = ServicesRes.strings.services_employees_title.desc()
        employees.pickerType = SingleSelectFieldState.PickerType.SCREEN
        employees.addItemText = ServicesRes.strings.services_employees_add.desc()
        employees.placeholder = ServicesRes.strings.services_employees_empty.desc()
        employees.onItemsPicked = weakVMClosure { vm, list -> vm.uiState.employees.pick(list) }
        employees.onItemsRemoveRequested = weakVMClosure { vm, list ->
            vm.uiState.employees.unpick(list)
        }

        deleteButton.text = ServicesRes.strings.services_delete_button.desc()
        deleteButton.isVisible = false
        deleteButton.onClick = weakVMClosure { it.onDeleteClicked() }
    }
}
