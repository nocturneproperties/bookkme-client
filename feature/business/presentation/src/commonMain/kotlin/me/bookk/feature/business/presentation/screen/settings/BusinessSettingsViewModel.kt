package me.bookk.feature.business.presentation.screen.settings

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.desc.image.asImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import library.device.api.DeviceFacade
import library.images.api.ImageProcessor
import library.money.api.Currency
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.error.PresentationNotification.GlobalMessage
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.asPhone
import me.bookk.designsystem.resources.icon.phone
import me.bookk.designsystem.resources.image.BytesImageDesc
import me.bookk.designsystem.resources.toOneLine
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.schedule.ScheduleBinder
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.business.domain.api.business.GetBusinessLogo
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.Business.Social
import me.bookk.feature.business.domain.api.entity.Business.SocialKind
import me.bookk.feature.business.domain.api.entity.ClientDataRetention
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.business.presentation.BusinessStateFactory
import me.bookk.feature.business.presentation.screen.schedule.toWeekSchedule
import me.bookk.feature.business.presentation.screen.schedule.toWorkingSchedule
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsDestination
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsState
import me.bookk.feature.business.presentation.screen.settings.state.CurrencyUI
import me.bookk.feature.business.presentation.screen.settings.state.toCurrencyUI
import kotlin.uuid.Uuid

class BusinessSettingsViewModel(
    private val deviceFacade: DeviceFacade,
    private val updateBusiness: UpdateBusiness,
    private val imageProcessor: ImageProcessor,
    private val getBusinessLogo: GetBusinessLogo,
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
    private val getCachedBusinessAccess: GetCachedBusinessAccess,
    dateLocalizer: DateLocalizer,
    stateFactory: BusinessStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: BusinessSettingsState = stateFactory.createBusinessSettingsState().setup()
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        isVisible = false,
        onClick = weakVMClosure { it.onSaveClick() },
    )
    private val scheduleBinder = ScheduleBinder(
        state = uiState.schedule,
        dateLocalizer = dateLocalizer,
        onChanged = weakVMClosure { it.invalidateSaveState() },
    )
    private var referenceBusiness: Business? = null
    private var businessLocation: Business.Location? = null
    private var pickedLogo: BytesImageDesc? = null
    private var storedLogo: BytesImageDesc? = null

    init {
        getCachedBusinessAccess()?.let { renderEditable(it.business.permissions.business.update) }
        observeCurrentBusiness()
        observeStoredLogo()
    }

    private fun BusinessSettingsState.setup() = apply {
        appBar.title = BusinessRes.strings.business_settings_title.desc()
        appBar.onBackClick = weakVMClosure { it.onBackClick() }
        setupLogo()
        setupDetails()
        setupLocation()
        setupContacts()
        setupMoneyAndData()
        schedule.weeklyHoursNote =
            BusinessRes.strings.business_settings_schedule_followers_note.desc()
        schedule.extraWorkDays.notes = listOf(
            DesignSystem.strings.schedule_extra_work_days_note.desc(),
            BusinessRes.strings.business_settings_extra_work_days_note.desc(),
        )
    }

    private fun BusinessSettingsState.setupLogo() {
        logoHint =
            BusinessRes.strings.business_settings_logo_supporting.format(LOGO_SIDE, LOGO_SIDE)
        changeLogo.text = BusinessRes.strings.business_settings_logo_change.desc()
        changeLogo.onClick = weakVMClosure { it.uiState.isLogoPickerVisible = true }
        onLogoPicked = weakVMClosure { viewModel, imageUri -> viewModel.onLogoPicked(imageUri) }
    }

    private fun BusinessSettingsState.setupDetails() {
        name.apply {
            label = BusinessRes.strings.business_settings_name_title.desc()
            placeholder = BusinessRes.strings.business_settings_name_hint.desc()
            onTextChanged = weakVMClosure { viewModel, text -> viewModel.onNameChanged(text) }
        }
        description.apply {
            label = BusinessRes.strings.business_settings_description_title.desc()
            placeholder = BusinessRes.strings.business_settings_description_hint.desc()
            supportingTextRes = BusinessRes.strings.business_settings_description_supporting.desc()
            onTextChanged = weakVMClosure { viewModel, text ->
                viewModel.onDescriptionChanged(text)
            }
        }
    }

    private fun BusinessSettingsState.setupLocation() {
        address.apply {
            label = BusinessRes.strings.business_settings_address_title.desc()
            placeholder = BusinessRes.strings.business_settings_address_hint.desc()
            supportingTextRes = BusinessRes.strings.business_settings_address_supporting.desc()
            onTextChanged = weakVMClosure { viewModel, text ->
                viewModel.onOneLineChanged(viewModel.uiState.address, text)
            }
        }
        location.apply {
            label = BusinessRes.strings.business_settings_coordinates_label.desc()
            placeholder = BusinessRes.strings.business_settings_location_hint.desc()
            supportingTextRes = BusinessRes.strings.business_settings_location_supporting.desc()
            inputType = InputType.ASCII
            onTextChanged = weakVMClosure { viewModel, text -> viewModel.onLocationChanged(text) }
        }
        testLocation.text = BusinessRes.strings.business_settings_location_test.desc()
        testLocation.isEnabled = false
        testLocation.onClick = weakVMClosure { it.onTestLocationClick() }
    }

    private fun BusinessSettingsState.setupContacts() {
        phone.apply {
            label = BusinessRes.strings.business_settings_phone_label.desc()
            placeholder = BusinessRes.strings.business_settings_phone_hint.desc()
            startIcon = ImageDesc.phone
            inputType = InputType.PHONE
            onTextChanged = weakVMClosure { viewModel, text -> viewModel.onPhoneChanged(text) }
        }
        telegram.apply {
            label = BusinessRes.strings.business_settings_telegram_label.desc()
            placeholder = BusinessRes.strings.business_settings_telegram_hint.desc()
            startIcon = DesignSystem.images.telegram.asImageDesc()
            onTextChanged = weakVMClosure { viewModel, text ->
                viewModel.onOneLineChanged(viewModel.uiState.telegram, text)
            }
        }
        instagram.apply {
            label = BusinessRes.strings.business_settings_instagram_label.desc()
            placeholder = BusinessRes.strings.business_settings_instagram_hint.desc()
            startIcon = DesignSystem.images.instagram.asImageDesc()
            onTextChanged = weakVMClosure { viewModel, text ->
                viewModel.onOneLineChanged(viewModel.uiState.instagram, text)
            }
        }
        viber.apply {
            label = BusinessRes.strings.business_settings_viber_label.desc()
            placeholder = BusinessRes.strings.business_settings_viber_hint.desc()
            startIcon = DesignSystem.images.viber.asImageDesc()
            onTextChanged = weakVMClosure { viewModel, text ->
                viewModel.onOneLineChanged(viewModel.uiState.viber, text)
            }
        }
    }

    private fun BusinessSettingsState.setupMoneyAndData() {
        currency.apply {
            textField.label = BusinessRes.strings.business_settings_currency_title.desc()
            textField.placeholder = BusinessRes.strings.business_settings_currency_label.desc()
            textField.supportingTextRes =
                BusinessRes.strings.business_settings_currency_supporting.desc()
            pickerTitle = BusinessRes.strings.business_settings_currency_title.desc()
            onItemPicked = weakVMClosure { viewModel, currency ->
                currency?.let { viewModel.onCurrencySelected(it) }
            }
        }
        clientDataRetentionMonths.apply {
            label = BusinessRes.strings.business_settings_retention_title.desc()
            suffix = BusinessRes.strings.business_settings_retention_months.desc()
            supportingTextRes = BusinessRes.strings.business_settings_retention_explanation.desc()
            inputType = InputType.DIGIT
            enabled = false
            onTextChanged = weakVMClosure { viewModel, text ->
                viewModel.onRetentionChanged(text)
            }
        }
    }

    private fun observeCurrentBusiness() {
        observeDashboardBusinessChanges()
            .flowOn(DispatcherProvider.io)
            .filterNotNull()
            .distinctUntilChanged()
            .safeOnEach { renderBusiness(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderBusiness(business: Business) {
        refreshLogo(business.id)
        referenceBusiness = business
        uiState.apply {
            renderDetails(business)
            renderCurrency(business)
            renderSocials(business)
            clientDataRetentionMonths.text = business.clientDataRetentionMonths.toString()
        }
        validateLocation()
        validateRetention()
        renderSchedule(business.schedule)
        renderEditable(business.permissions.business.update)
        invalidateSaveState()
    }

    private fun refreshLogo(businessId: Uuid) {
        launch(
            key = LOGO_REFRESH_KEY,
            launchIn = DispatcherProvider.io,
            call = { getBusinessLogo.refresh(businessId) },
            onError = { handleError(it) },
        )
    }

    private fun BusinessSettingsState.renderDetails(business: Business) {
        name.apply {
            text = business.name
            isValid = true
        }
        logoInitials = business.name.initials()
        description.apply {
            text = business.description
            isValid = true
        }
        location.text = business.location?.toString().orEmpty()
        address.apply {
            text = business.address
            isValid = true
        }
    }

    private fun BusinessSettingsState.renderCurrency(business: Business) {
        currency.apply {
            replaceOptions(Money.SupportedCurrency.entries.toCurrencyUI())
            selectedItem = options
                .first {
                    it.domainValue == Money.SupportedCurrency.valueOf(business.currency.code())
                }
                .also { textField.updateText(it.displayName) }
        }
    }

    private fun BusinessSettingsState.renderSocials(business: Business) {
        instagram.apply {
            text = business.socials[SocialKind.INSTAGRAM]?.value.orEmpty()
            isValid = true
        }
        telegram.apply {
            text = business.socials[SocialKind.TELEGRAM]?.value.orEmpty()
            isValid = true
        }
        viber.apply {
            text = business.socials[SocialKind.VIBER]?.value.orEmpty()
            isValid = true
        }
        phone.apply {
            text = business.socials[SocialKind.PHONE]?.value.orEmpty()
            isValid = true
        }
    }

    private fun renderEditable(isEditable: Boolean) = with(uiState) {
        name.enabled = isEditable
        description.enabled = isEditable
        address.enabled = isEditable
        location.enabled = isEditable
        phone.enabled = isEditable
        instagram.enabled = isEditable
        telegram.enabled = isEditable
        viber.enabled = isEditable
        currency.textField.enabled = isEditable
        clientDataRetentionMonths.enabled = isEditable
        changeLogo.isEnabled = isEditable && !changeLogo.isLoading
        save.isVisible = isEditable
        scheduleBinder.isEditable = isEditable
    }

    private fun observeStoredLogo() {
        observeDashboardBusinessChanges()
            .filterNotNull()
            .map { it.id }
            .distinctUntilChanged()
            .flatMapLatest { getBusinessLogo.flow(it) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderStoredLogo(it) }
            .observe()
    }

    private fun renderStoredLogo(image: ByteArray?) {
        storedLogo = image?.let(::BytesImageDesc)
        renderLogo()
    }

    private fun renderLogo() {
        uiState.logo = pickedLogo ?: storedLogo
    }

    private fun onBackClick() {
        if (hasUnsavedChanges()) {
            uiState.notifications.add(unsavedChangesConfirmation())
        } else {
            uiState.navigation.push(BusinessSettingsDestination.Back)
        }
    }

    private fun unsavedChangesConfirmation(): PresentationNotification.Message {
        return PresentationNotification.Message(
            title = BusinessRes.strings.business_settings_unsaved_changes_title.desc(),
            message = BusinessRes.strings.business_settings_unsaved_changes_message.desc(),
            buttons = listOf(
                ButtonDescriptor(
                    text = BusinessRes.strings.business_settings_keep_editing.desc(),
                    actionType = ActionType.CANCEL,
                ),
                ButtonDescriptor(
                    text = BusinessRes.strings.business_settings_unsaved_changes_discard.desc(),
                    actionType = ActionType.NEGATIVE,
                    onClick = weakVMClosure {
                        it.uiState.navigation.push(BusinessSettingsDestination.Back)
                    },
                ),
            ),
        )
    }

    private fun onLogoPicked(imageUri: String) {
        launch(
            key = LOGO_KEY,
            launchBehaviour = LaunchBehaviour.DropOldest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.changeLogo.startLoading() },
            call = { imageProcessor.squareThumbnail(imageUri, LOGO_SIDE, LOGO_MAX_BYTES) },
            onComplete = { showLogo(BytesImageDesc(it)) },
            onError = { showLogoError(it) },
            onTerminate = { uiState.changeLogo.stopLoading(enable = isEditable()) },
        )
    }

    private fun showLogo(logo: BytesImageDesc) {
        pickedLogo = logo
        renderLogo()
        invalidateSaveState()
    }

    private fun showLogoError(error: Throwable) {
        if (error is ImageProcessor.Error.Unreadable) {
            uiState.notifications.add(
                PresentationNotification.Message.simple(
                    BusinessRes.strings.business_settings_logo_unreadable.desc(),
                ),
            )
        } else {
            uiState.notifications.add(error.notification())
        }
    }

    private fun isEditable(): Boolean {
        return referenceBusiness?.permissions?.business?.update == true
    }

    private fun onSaveClick() {
        val logo = pickedLogo
        val update = businessUpdate(logo) ?: return

        launch(
            key = SAVE_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = { updateBusiness(update) },
            onComplete = { onSaved(it, logo) },
            onError = { showSaveError(it) },
            onTerminate = {
                save.stopLoading()
                invalidateSaveState()
            },
        )
    }

    private fun businessUpdate(logo: BytesImageDesc?): Business.Update? {
        val reference = referenceBusiness ?: return null
        return Business.Update(
            id = reference.id,
            name = uiState.name.text.trim(),
            description = uiState.description.text.trim(),
            address = uiState.address.text.trim(),
            location = businessLocation,
            currency = Currency(uiState.currency.selectedItem!!.domainValue.name),
            socials = listOf(
                Social(SocialKind.PHONE, uiState.phone.text.trim()),
                Social(SocialKind.INSTAGRAM, uiState.instagram.text.trim()),
                Social(SocialKind.VIBER, uiState.viber.text.trim()),
                Social(SocialKind.TELEGRAM, uiState.telegram.text.trim()),
            )
                .associateBy { it.kind },
            schedule = snapshotSchedule(),
            clientDataRetentionMonths = uiState.clientDataRetentionMonths.text.toInt(),
            logo = logo?.bytes,
        )
    }

    private fun onSaved(business: Business, logo: BytesImageDesc?) {
        if (pickedLogo == logo) pickedLogo = null
        renderLogo()
        uiState.notifications.add(PresentationNotification.SuccessHaptic)
        referenceBusiness = business
        renderSchedule(business.schedule)
        uiState.notifications.add(
            GlobalMessage(BusinessRes.strings.business_settings_updated.desc()),
        )
    }

    private fun showSaveError(error: Throwable) {
        when (error) {
            is UpdateBusiness.Error.InvalidRetentionPeriod -> {
                uiState.clientDataRetentionMonths.showError(
                    BusinessRes.strings.business_settings_retention_error.desc(),
                )
            }

            is UpdateBusiness.Error.CurrencyLocked -> {
                showMessage(
                    BusinessRes.strings.business_settings_currency_locked_error.desc(),
                )
            }

            is UpdateBusiness.Error.ActiveDayWithoutWorkHours -> {
                showMessage(
                    BusinessRes.strings
                        .business_settings_active_day_without_work_hours_error
                        .desc(),
                )
            }

            is UpdateBusiness.Error.EmptyWorkHourRange -> {
                showMessage(
                    BusinessRes.strings.business_settings_empty_work_hour_range_error.desc(),
                )
            }

            is UpdateBusiness.Error.InvalidDayOffRange -> {
                showMessage(
                    BusinessRes.strings.business_settings_invalid_day_off_range_error.desc(),
                )
            }

            is UpdateBusiness.Error.ExtraWorkDayWithoutWorkHours -> {
                showMessage(DesignSystem.strings.schedule_extra_work_day_error_no_hours.desc())
            }

            is UpdateBusiness.Error.ExtraWorkDayInPast -> {
                showMessage(DesignSystem.strings.schedule_extra_work_day_error_in_past.desc())
            }

            is UpdateBusiness.Error.DuplicateExtraWorkDay -> {
                showMessage(DesignSystem.strings.schedule_extra_work_day_duplicate.desc())
            }

            is UpdateBusiness.Error.ExtraWorkDaysLimitReached -> {
                showMessage(DesignSystem.strings.schedule_extra_work_days_error_limit.desc())
            }

            is UpdateBusiness.Error.LogoRejected -> {
                showMessage(BusinessRes.strings.business_settings_logo_rejected.desc())
            }

            else -> {
                uiState.notifications.add(errorMapper.mapToNotification(error))
            }
        }
    }

    private fun showMessage(message: StringDesc) {
        uiState.notifications.add(PresentationNotification.Message.simple(message))
    }

    private fun onTestLocationClick() {
        businessLocation?.let {
            deviceFacade.openMapAt(it.lat, it.lng)
        }
    }

    private fun onNameChanged(name: String) {
        val formatted = name.toOneLine()
        uiState.name.text = formatted
        uiState.name.isValid = formatted.isNotBlank()
        uiState.name.validationState =
            if (!uiState.name.isValid) ValidationState.ERROR else ValidationState.DEFAULT
        uiState.name.supportingTextRes =
            DesignSystem.strings.error_empty.desc().takeIf { !uiState.name.isValid }
        uiState.logoInitials = formatted.initials()
        invalidateSaveState()
    }

    private fun onDescriptionChanged(description: String) {
        uiState.description.text = description
        invalidateSaveState()
    }

    private fun onLocationChanged(text: String) {
        uiState.location.text = text.toOneLine()
        validateLocation()
        invalidateSaveState()
    }

    private fun validateLocation() {
        val field = uiState.location
        val text = field.text.trim()
        businessLocation = text.toLocationOrNull()
        field.isValid = text.isEmpty() || businessLocation != null
        field.validationState =
            if (field.isValid) ValidationState.DEFAULT else ValidationState.ERROR
        field.supportingTextRes = if (field.isValid) {
            BusinessRes.strings.business_settings_location_supporting.desc()
        } else {
            BusinessRes.strings.business_settings_coordinates_error.desc()
        }
        uiState.testLocation.isEnabled = businessLocation != null
    }

    private fun onRetentionChanged(text: String) {
        uiState.clientDataRetentionMonths.text = text
        validateRetention()
        invalidateSaveState()
    }

    private fun validateRetention() {
        val field = uiState.clientDataRetentionMonths
        val months = field.text.toIntOrNull()
        field.isValid = months != null &&
            months in ClientDataRetention.ALLOWED_MONTHS &&
            field.text.all { it.isDigit() }
        field.validationState =
            if (field.isValid) ValidationState.DEFAULT else ValidationState.ERROR
        field.supportingTextRes = if (field.isValid) {
            BusinessRes.strings.business_settings_retention_explanation.desc()
        } else {
            BusinessRes.strings.business_settings_retention_error.desc()
        }
    }

    private fun onCurrencySelected(currencyUI: CurrencyUI) {
        uiState.currency.selectedItem = currencyUI
        uiState.currency.textField.updateText(currencyUI.displayName)
        invalidateSaveState()
    }

    private fun onPhoneChanged(phone: String) {
        uiState.phone.text = phone.asPhone()
        invalidateSaveState()
    }

    private fun onOneLineChanged(field: TextFieldState, text: String) {
        field.text = text.toOneLine()
        invalidateSaveState()
    }

    private fun snapshotSchedule(): WorkingSchedule {
        return scheduleBinder.snapshot().toWorkingSchedule()
    }

    private fun renderSchedule(workingSchedule: WorkingSchedule) {
        scheduleBinder.render(workingSchedule.toWeekSchedule())
    }

    private fun invalidateSaveState() {
        val isAllFieldsValid = uiState.name.isValid &&
            uiState.description.isValid &&
            uiState.address.isValid &&
            uiState.location.isValid &&
            uiState.phone.isValid &&
            uiState.instagram.isValid &&
            uiState.telegram.isValid &&
            uiState.viber.isValid &&
            uiState.clientDataRetentionMonths.isValid
        save.isEnabled = !save.isLoading && isAllFieldsValid && hasUnsavedChanges()
    }

    private fun hasUnsavedChanges(): Boolean {
        val reference = referenceBusiness ?: return false
        return pickedLogo != null ||
            uiState.name.text != reference.name ||
            uiState.description.text != reference.description ||
            uiState.address.text != reference.address ||
            uiState.currency.selectedItem?.domainValue?.code != reference.currency.code() ||
            !uiState.location.isValid ||
            businessLocation != reference.location ||
            uiState.instagram.text != reference.socials[SocialKind.INSTAGRAM]?.value.orEmpty() ||
            uiState.telegram.text != reference.socials[SocialKind.TELEGRAM]?.value.orEmpty() ||
            uiState.viber.text != reference.socials[SocialKind.VIBER]?.value.orEmpty() ||
            uiState.phone.text != reference.socials[SocialKind.PHONE]?.value.orEmpty() ||
            uiState.clientDataRetentionMonths.text.toIntOrNull() !=
            reference.clientDataRetentionMonths ||
            !uiState.clientDataRetentionMonths.isValid ||
            isScheduleChanged(reference.schedule)
    }

    private fun isScheduleChanged(reference: WorkingSchedule): Boolean {
        val current = snapshotSchedule()
        return current.days != reference.days ||
            current.dayOffs != reference.dayOffs ||
            current.extraWorkDays != reference.extraWorkDays.sortedBy { it.date }
    }

    companion object {
        private const val SAVE_KEY = "business_settings_save"
        private const val LOGO_KEY = "business_settings_logo"
        private const val LOGO_REFRESH_KEY = "business_settings_logo_refresh"
        private const val LOGO_SIDE = 256
        private const val LOGO_MAX_BYTES = 200 * 1024
        private const val MAX_INITIALS = 2
        private val LATITUDES = -90.0..90.0
        private val LONGITUDES = -180.0..180.0
        private val WHITESPACE = Regex("\\s+")

        private fun String.initials(): String {
            return trim()
                .split(WHITESPACE)
                .filter { it.isNotEmpty() }
                .take(MAX_INITIALS)
                .joinToString("") { it.first().uppercase() }
        }

        private fun String.toLocationOrNull(): Business.Location? {
            val parts = split(',').map { it.trim().toDoubleOrNull() }
            if (parts.size != 2) return null

            val (lat, lng) = parts
            if (lat == null || lng == null) return null
            if (lat !in LATITUDES || lng !in LONGITUDES) return null
            return Business.Location(lat, lng)
        }
    }
}
