package me.bookk.feature.appointments.presentation.screen.settings

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.refreshErrorBanner
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.UpdateAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.ReminderOffset
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

/**
 * Working schedule and day offs are owned by the business and edited on the business settings
 * screen — this screen only covers the appointment-specific preferences.
 */
class AppointmentSettingsViewModel(
    @InjectedParam private val businessId: Uuid,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val updateAppointmentSettings: UpdateAppointmentSettings,
    stateFactory: AppointmentsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private var loadedSettings: AppointmentSettings? = null

    val uiState: AppointmentSettingsState = stateFactory.createAppointmentSettingsState().setup()
    private val save: AppBarActionState = uiState.appBar.action(
        contentDescription = DesignSystem.strings.action_save.desc(),
        onClick = weakVMClosure { it.onSaveClick() },
    ).apply {
        isEnabled = false
    }

    init {
        uiState.appBar.actions.replace(listOf(save))
        observeSettings()
        loadSettings()
    }

    private fun observeSettings() {
        getAppointmentSettings.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { settings ->
                settings?.let {
                    loadedSettings = it
                    renderSettings(it)
                }
            }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun loadSettings() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.bannerError = uiState.bannerError?.retrying() },
            call = { getAppointmentSettings.refresh(businessId) },
            onComplete = { uiState.bannerError = null },
            onError = { showRefreshError(it) },
        )
    }

    private fun showRefreshError(error: Throwable) {
        uiState.bannerError = refreshErrorBanner(
            error = error,
            notifications = uiState.notifications,
            retry = weakVMClosure { it.loadSettings() },
        )
    }

    private fun onSaveClick() {
        val appointmentSettings = loadedSettings?.let { snapshotState(it) } ?: return
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = { updateAppointmentSettings(appointmentSettings) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                loadedSettings = it
                uiState.notifications.add(
                    PresentationNotification.GlobalMessage(
                        AppointmentsRes.strings.appointments_settings_updated.desc(),
                    ),
                )
                uiState.navigation.push(AppointmentSettingsDestination.Back)
            },
            onError = { showSaveError(it) },
            onTerminate = { save.stopLoading(enable = hasUnsavedChanges()) },
        )
    }

    private fun showSaveError(error: Throwable) {
        if (error is UpdateAppointmentSettings.Error.ClientRemindersInvalid) {
            uiState.notifications.add(
                PresentationNotification.GlobalMessage(
                    text = AppointmentsRes.strings.appointments_settings_reminders_invalid.desc(),
                    state = PresentationNotification.GlobalMessage.State.ERROR,
                ),
            )
        } else {
            uiState.notifications.add(error.notification())
        }
    }

    private fun snapshotState(loaded: AppointmentSettings): AppointmentSettings {
        return loaded.copy(
            automaticApproval = uiState.automaticApproval.isChecked,
            automaticCompletion = uiState.automaticCompletion.isChecked,
            onlineBookingPaused = uiState.pauseOnlineBooking.isChecked,
            maxBookingDaysAhead =
            uiState.bookingLimit.selectedItem?.domain ?: loaded.maxBookingDaysAhead,
            inBetweenBreakInMinutes =
            uiState.minimalBreak.text.toIntOrNull() ?: DEFAULT_BREAK_MINUTES,
            appointmentNote = uiState.note.text,
            clientReminders = ReminderOffset.entries.filter { uiState.reminder(it).isChecked },
        )
    }

    private fun hasUnsavedChanges(): Boolean {
        val loaded = loadedSettings ?: return false
        return snapshotState(loaded) != loaded
    }

    private fun renderSaveAvailability() {
        if (save.isLoading) return
        save.isEnabled = hasUnsavedChanges()
    }

    private fun renderSettings(settings: AppointmentSettings) {
        with(uiState) {
            automaticApproval.isChecked = settings.automaticApproval
            automaticCompletion.isChecked = settings.automaticCompletion
            pauseOnlineBooking.isChecked = settings.onlineBookingPaused
            note.text = settings.appointmentNote
            minimalBreak.text = settings.inBetweenBreakInMinutes.toString()
        }
        renderBookingLimit(settings.maxBookingDaysAhead)
        ReminderOffset.entries.forEach {
            uiState.reminder(it).isChecked = it in settings.clientReminders
        }
        renderReminderLimit()
        renderSaveAvailability()
    }

    private fun renderBookingLimit(maxBookingDaysAhead: Int) {
        val days = (BOOKING_LIMIT_LABELS.keys + maxBookingDaysAhead).sorted()
        val options = days.map { bookingLimitOption(it) }
        uiState.bookingLimit.replaceOptions(options)
        renderPickedBookingLimit(options.first { it.domain == maxBookingDaysAhead })
    }

    private fun bookingLimitOption(days: Int): BookingLimitPresentation {
        return SimplePickerPresentation(days.toString(), bookingLimitLabel(days), days)
    }

    private fun bookingLimitLabel(days: Int): StringDesc {
        return BOOKING_LIMIT_LABELS[days]?.desc()
            ?: AppointmentsRes.strings.appointments_settings_booking_limit_days.format(days)
    }

    private fun renderPickedBookingLimit(option: BookingLimitPresentation) {
        uiState.bookingLimit.selectedItem = option
        uiState.bookingLimit.textField.updateText(option.displayName)
    }

    private fun renderReminderLimit() {
        val reminders = ReminderOffset.entries.map { uiState.reminder(it) }
        val isLimitReached = reminders.count { it.isChecked } >= ReminderOffset.MAX_CLIENT_REMINDERS
        reminders.forEach { it.isEnabled = it.isChecked || !isLimitReached }
    }

    private fun AppointmentSettingsState.reminder(offset: ReminderOffset): BooleanState {
        return when (offset) {
            ReminderOffset.ONE_HOUR -> reminderOneHour
            ReminderOffset.TWO_HOURS -> reminderTwoHours
            ReminderOffset.ONE_DAY -> reminderOneDay
            ReminderOffset.TWO_DAYS -> reminderTwoDays
        }
    }

    private fun AppointmentSettingsState.setup() = apply {
        setupAppBar()
        setupAutomaticApproval()
        setupAutomaticCompletion()
        setupPauseOnlineBooking()
        setupBookingLimit()
        setupMinimalBreak()
        setupNote()
        setupReminders()
    }

    private fun AppointmentSettingsState.setupReminders() {
        ReminderOffset.entries.forEach { offset ->
            val reminder = reminder(offset)
            reminder.text = offset.label()
            reminder.onCheckedChange = weakVMClosure { vm, checked ->
                vm.uiState.reminder(offset).isChecked = checked
                vm.renderReminderLimit()
                vm.renderSaveAvailability()
            }
        }
    }

    private fun ReminderOffset.label(): StringDesc {
        val strings = AppointmentsRes.strings
        return when (this) {
            ReminderOffset.ONE_HOUR -> strings.appointments_settings_reminder_one_hour
            ReminderOffset.TWO_HOURS -> strings.appointments_settings_reminder_two_hours
            ReminderOffset.ONE_DAY -> strings.appointments_settings_reminder_one_day
            ReminderOffset.TWO_DAYS -> strings.appointments_settings_reminder_two_days
        }.desc()
    }

    private fun AppointmentSettingsState.setupNote() {
        note.placeholder = AppointmentsRes.strings.appointments_settings_note_placeholder.desc()
        note.maxLength = NOTE_MAX_LENGTH
        note.onTextChanged = weakVMClosure { vm, v ->
            vm.uiState.note.text = v
            vm.renderSaveAvailability()
        }
    }

    private fun AppointmentSettingsState.setupAutomaticApproval() {
        automaticApproval.text =
            AppointmentsRes.strings.appointments_settings_automatic_approval.desc()
        automaticApproval.onCheckedChange = weakVMClosure { vm, v ->
            vm.uiState.automaticApproval.isChecked = v
            vm.renderSaveAvailability()
        }
    }

    private fun AppointmentSettingsState.setupAutomaticCompletion() {
        automaticCompletion.text =
            AppointmentsRes.strings.appointments_settings_automatic_completion.desc()
        automaticCompletion.supportingTextRes =
            AppointmentsRes.strings.appointments_settings_automatic_completion_footer.desc()
        automaticCompletion.onCheckedChange = weakVMClosure { vm, v ->
            vm.uiState.automaticCompletion.isChecked = v
            vm.renderSaveAvailability()
        }
    }

    private fun AppointmentSettingsState.setupPauseOnlineBooking() {
        pauseOnlineBooking.text =
            AppointmentsRes.strings.appointments_settings_pause_online_booking.desc()
        pauseOnlineBooking.supportingTextRes =
            AppointmentsRes.strings.appointments_settings_pause_online_booking_footer.desc()
        pauseOnlineBooking.onCheckedChange = weakVMClosure { vm, v ->
            vm.uiState.pauseOnlineBooking.isChecked = v
            vm.renderSaveAvailability()
        }
    }

    private fun AppointmentSettingsState.setupBookingLimit() {
        val label = AppointmentsRes.strings.appointments_settings_booking_limit.desc()
        bookingLimit.pickerTitle = label
        bookingLimit.textField.label = label
        bookingLimit.textField.supportingTextRes =
            AppointmentsRes.strings.appointments_settings_booking_limit_footer.desc()
        bookingLimit.onItemPicked = weakVMClosure { vm, option: BookingLimitPresentation? ->
            option?.let { vm.renderPickedBookingLimit(it) }
            vm.renderSaveAvailability()
        }
    }

    private fun AppointmentSettingsState.setupAppBar() {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_settings_title.desc()
        appBar.onBackClick = weakVMClosure { it.onBackClick() }
    }

    private fun onBackClick() {
        if (hasUnsavedChanges()) {
            uiState.notifications.add(unsavedChangesConfirmation())
        } else {
            uiState.navigation.push(AppointmentSettingsDestination.Back)
        }
    }

    private fun unsavedChangesConfirmation(): PresentationNotification.Message {
        val strings = AppointmentsRes.strings
        return PresentationNotification.Message(
            title = strings.appointments_settings_unsaved_changes_title.desc(),
            message = strings.appointments_settings_unsaved_changes_message.desc(),
            buttons = listOf(
                ButtonDescriptor(
                    text = strings.appointments_settings_keep_editing.desc(),
                    actionType = ActionType.CANCEL,
                ),
                ButtonDescriptor(
                    text = strings.appointments_settings_unsaved_changes_discard.desc(),
                    actionType = ActionType.NEGATIVE,
                    onClick = weakVMClosure {
                        it.uiState.navigation.push(AppointmentSettingsDestination.Back)
                    },
                ),
            ),
        )
    }

    private fun AppointmentSettingsState.setupMinimalBreak() {
        minimalBreak.label = AppointmentsRes.strings.appointments_settings_minimal_break.desc()
        minimalBreak.suffix = DesignSystem.strings.common_min.desc()
        minimalBreak.inputType = InputType.DIGIT
        minimalBreak.onTextChanged = weakVMClosure { vm, v ->
            vm.uiState.minimalBreak.text = v.filter { it.isDigit() }
            vm.renderSaveAvailability()
        }
        minimalBreak.supportingTextRes =
            AppointmentsRes.strings.appointments_settings_break_footer.desc()
    }

    private companion object {
        const val DEFAULT_BREAK_MINUTES = 10
        const val NOTE_MAX_LENGTH = 2048
        val BOOKING_LIMIT_LABELS = with(AppointmentsRes.strings) {
            mapOf(
                7 to appointments_settings_booking_limit_one_week,
                14 to appointments_settings_booking_limit_two_weeks,
                30 to appointments_settings_booking_limit_one_month,
                60 to appointments_settings_booking_limit_two_months,
                90 to appointments_settings_booking_limit_three_months,
                180 to appointments_settings_booking_limit_six_months,
                365 to appointments_settings_booking_limit_one_year,
                730 to appointments_settings_booking_limit_two_years,
            )
        }
    }
}
