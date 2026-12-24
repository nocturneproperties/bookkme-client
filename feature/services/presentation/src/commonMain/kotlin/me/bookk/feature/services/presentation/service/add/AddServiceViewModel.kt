package me.bookk.feature.services.presentation.service.add

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.flowOn
import library.money.api.Currency
import library.money.api.Money
import library.money.api.Money.SupportedCurrency
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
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
import me.bookk.feature.services.domain.api.GetBusinessCurrency
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.CreateService
import me.bookk.feature.services.domain.api.service.GetServiceEmployees
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee
import me.bookk.feature.services.presentation.ServicesStateFactory
import me.bookk.feature.services.presentation.service.ServiceEmployeeOption
import me.bookk.feature.services.presentation.service.ServiceGroupOption
import me.bookk.feature.services.presentation.service.add.AddServiceDestination.Back
import me.bookk.feature.services.presentation.service.serviceVisibilityHint
import me.bookk.feature.services.presentation.service.toDurationInput
import me.bookk.feature.services.presentation.service.toPriceInput
import org.koin.core.annotation.InjectedParam
import kotlin.properties.Delegates
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class AddServiceViewModel(
    @InjectedParam private val businessId: Uuid,
    private val createService: CreateService,
    private val getServiceGroups: GetServiceGroups,
    private val getBusinessCurrency: GetBusinessCurrency,
    private val getServiceEmployees: GetServiceEmployees,
    stateFactory: ServicesStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AddServiceState = stateFactory.createServiceState()
    private val create: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_create.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onCreateClick() },
    )
    private var currency: SupportedCurrency by Delegates.notNull()

    init {
        loadCurrency()
        observeGroups()
        refreshGroups()
        observeEmployees()
        refreshEmployees()
    }

    private fun loadCurrency() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getBusinessCurrency(businessId) },
            onComplete = {
                currency = it
                uiState.setup(it)
            },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun observeGroups() {
        getServiceGroups.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderGroups(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun refreshGroups() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getServiceGroups.refresh(businessId) },
            onError = { handleError(it) },
        )
    }

    private fun observeEmployees() {
        getServiceEmployees.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderEmployees(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun refreshEmployees() {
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
        prefillCurrentUser(options)
    }

    private fun prefillCurrentUser(options: List<ServiceEmployeeOption>) {
        val currentUser = options.filter { it.domain.isCurrentUser }
        if (!uiState.employees.isFirstPickHappened && currentUser.isNotEmpty()) {
            uiState.employees.replacePicked(currentUser)
        }
    }

    private fun renderGroups(groups: List<ServiceGroup>) {
        val pickedId = uiState.group.selectedItem?.domain?.id
        val group = groups.firstOrNull { it.id == pickedId } ?: groups.singleOrNull()
        if (group != null) {
            onGroupSelected(ServiceGroupOption(group))
        } else {
            clearGroup()
        }
    }

    private fun clearGroup() {
        uiState.group.selectedItem = null
        uiState.group.textField.text = ""
        uiState.group.textField.isValid = false
        invalidateButton()
    }

    private fun onGroupSelected(group: ServiceGroupOption) {
        uiState.group.selectedItem = group
        uiState.group.textField.text = group.domain.name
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

    private fun onPriceChanged(price: String) {
        uiState.price.text = price.toPriceInput()
        uiState.price.isValid = uiState.price.text.toFloatOrNull() != null
        invalidateButton()
    }

    private fun onEnabledChanged(enabled: Boolean) {
        uiState.enabled.isChecked = enabled
        uiState.enabled.supportingTextRes = serviceVisibilityHint(enabled)
    }

    private fun onCreateClick() {
        val group = uiState.group.selectedItem?.domain ?: return
        val employeeIds = uiState.employees.selectedItems.map { it.item.domain.id }.toSet()
        val service = Service(
            id = Uuid.random(),
            businessId = businessId,
            group = group,
            name = uiState.name.text,
            duration = uiState.duration.text.toInt().minutes,
            price = Money(uiState.price.text.toDouble(), currency),
            isAvailable = uiState.enabled.isChecked,
            createdAt = Clock.System.now(),
        )
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { create.startLoading() },
            call = { createService(service, employeeIds) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(Back)
            },
            onError = { showCreateError(it) },
            onTerminate = { create.stopLoading() },
        )
    }

    private fun showCreateError(error: Throwable) {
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
            is CreateService.Error.NameAlreadyExists -> strings.services_name_exists_error
            is CreateService.Error.InvalidName -> strings.services_invalid_name_error
            is CreateService.Error.GroupNotFound -> strings.services_group_not_found_error
            is CreateService.Error.InvalidPricePrecision -> strings.services_price_precision_error
            is CreateService.Error.ServicesLimitReached -> strings.services_limit_reached_error
            is CreateService.Error.EmployeeNotFound -> strings.services_employee_not_found_error
            is CreateService.Error.TooManyEmployees -> strings.services_too_many_employees_error
            else -> null
        }
    }

    private fun invalidateButton() {
        create.isEnabled = uiState.name.isValid &&
            uiState.group.selectedItem != null &&
            uiState.price.isValid &&
            uiState.duration.isValid
    }

    private fun AddServiceState.setup(currency: SupportedCurrency) = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = ServicesRes.strings.services_create_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }

        name.label = ServicesRes.strings.services_create_name.desc()
        name.onTextChanged = weakVMClosure { vm, name -> vm.onNameChanged(name) }
        name.isValid = false
        name.inputType = InputType.TEXT
        name.placeholder = ServicesRes.strings.services_create_name_placeholder.desc()

        group.textField.label = ServicesRes.strings.services_create_group.desc()
        group.onItemPicked = weakVMClosure { vm, item -> item?.let { vm.onGroupSelected(it) } }
        group.textField.isValid = false
        group.textField.placeholder = ServicesRes.strings.services_create_group_placeholder.desc()
        group.pickerType = SingleSelectFieldState.PickerType.SCREEN

        duration.label = ServicesRes.strings.services_create_duration.desc()
        duration.placeholder = ServicesRes.strings.services_create_duration_placeholder.desc()
        duration.suffix = DesignSystem.strings.common_min.desc()
        duration.onTextChanged = weakVMClosure { vm, duration -> vm.onDurationChanged(duration) }
        duration.isValid = false
        duration.inputType = InputType.DIGIT

        price.label = ServicesRes.strings.services_create_price.desc()
        price.placeholder = ServicesRes.strings.services_create_price_placeholder.desc()
        price.onTextChanged = weakVMClosure { vm, price -> vm.onPriceChanged(price) }
        price.suffix = Currency(currency.code).symbol().desc()
        price.isValid = false
        price.inputType = InputType.DECIMAL

        enabled.text = ServicesRes.strings.services_create_visible.desc()
        enabled.isChecked = true
        enabled.supportingTextRes = serviceVisibilityHint(enabled.isChecked)
        enabled.onCheckedChange = weakVMClosure { vm, enabled -> vm.onEnabledChanged(enabled) }

        employees.pickerTitle = ServicesRes.strings.services_employees_title.desc()
        employees.pickerType = SingleSelectFieldState.PickerType.SCREEN
        employees.addItemText = ServicesRes.strings.services_employees_add.desc()
        employees.placeholder = ServicesRes.strings.services_employees_empty.desc()
        employees.onItemsPicked = weakVMClosure { vm, list -> vm.uiState.employees.pick(list) }
        employees.onItemsRemoveRequested = weakVMClosure { vm, list ->
            vm.uiState.employees.unpick(list)
        }
    }
}
