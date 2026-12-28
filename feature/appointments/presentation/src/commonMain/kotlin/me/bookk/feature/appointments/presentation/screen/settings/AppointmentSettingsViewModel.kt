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
import me.bookk.designsystem.resources.toStringDescWithDays
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.UpdateAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.ReminderOffset
import me.bookk.feature.appointments.presentation.AppointmentsStateFactory
import org.koin.core.annotation.InjectedParam
import kotlin.time.Duration.Companion.minutes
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
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onSaveClick() },
    )

    init {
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
        val strings = AppointmentsRes.strings
        when (error) {
            is UpdateAppointmentSettings.Error.ClientRemindersInvalid -> {
                showErrorMessage(strings.appointments_settings_reminders_invalid.desc())
            }

            is UpdateAppointmentSettings.Error.MinBookingNoticeInvalid -> {
                showErrorMessage(strings.appointments_settings_min_notice_invalid.desc())
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun showErrorMessage(text: StringDesc) {
        uiState.notifications.add(
            PresentationNotification.GlobalMessage(
                text = text,
                state = PresentationNotification.GlobalMessage.State.ERROR,
            ),
        )
    }

    private fun snapshotState(loaded: AppointmentSettings): AppointmentSettings {
        return loaded.copy(
            automaticApproval = uiState.automaticApproval.isChecked,
            automaticCompletion = uiState.automaticCompletion.isChecked,
            onlineBookingPaused = uiState.pauseOnlineBooking.isChecked,
            maxBookingDaysAhead =
            uiState.bookingLimit.selectedItem?.domain ?: loaded.maxBookingDaysAhead,
            minBookingNoticeMinutes =
            uiState.minNotice.selectedItem?.domain ?: loaded.minBookingNoticeMinutes,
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
        renderMinNotice(settings.minBookingNoticeMinutes)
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
        uiState.bookingLimit.renderPicked(options.first { it.domain == maxBookingDaysAhead })
    }

    private fun bookingLimitOption(days: Int): BookingLimitPresentation {
        return SimplePickerPresentation(days.toString(), bookingLimitLabel(days), days)
    }

    private fun bookingLimitLabel(days: Int): StringDesc {
        return BOOKING_LIMIT_LABELS[days]?.desc()
            ?: AppointmentsRes.strings.appointments_settings_booking_limit_days.format(days)
    }

    private fun renderMinNotice(minBookingNoticeMinutes: Int) {
        val minutes = (MIN_NOTICE_LABELS.keys + minBookingNoticeMinutes).sorted()
        val options = minutes.map { minNoticeOption(it) }
        uiState.minNotice.replaceOptions(options)
        uiState.minNotice.renderPicked(options.first { it.domain == minBookingNoticeMinutes })
    }

    private fun minNoticeOption(minutes: Int): MinNoticePresentation {
        val label = MIN_NOTICE_LABELS[minutes]?.desc() ?: minutes.minutes.toStringDescWithDays()
        return SimplePickerPresentation(minutes.toString(), label, minutes)
    }

    private fun SingleSelectFieldState<SimplePickerPresentation<Int>>.renderPicked(
        option: SimplePickerPresentation<Int>,
    ) {
        selectedItem = option
        textField.updateText(option.displayName)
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
        setupMinNotice()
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
            option?.let { vm.uiState.bookingLimit.renderPicked(it) }
            vm.renderSaveAvailability()
        }
    }

    private fun AppointmentSettingsState.setupMinNotice() {
        val label = AppointmentsRes.strings.appointments_settings_min_notice.desc()
        minNotice.pickerTitle = label
        minNotice.textField.label = label
        minNotice.textField.supportingTextRes =
            AppointmentsRes.strings.appointments_settings_min_notice_footer.desc()
        minNotice.onItemPicked = weakVMClosure { vm, option: MinNoticePresentation? ->
            option?.let { vm.uiState.minNotice.renderPicked(it) }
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
        val MIN_NOTICE_LABELS = with(AppointmentsRes.strings) {
            mapOf(
                0 to appointments_settings_min_notice_none,
                30 to appointments_settings_min_notice_thirty_minutes,
                60 to appointments_settings_min_notice_one_hour,
                120 to appointments_settings_min_notice_two_hours,
                240 to appointments_settings_min_notice_four_hours,
                720 to appointments_settings_min_notice_twelve_hours,
                1440 to appointments_settings_min_notice_one_day,
                2880 to appointments_settings_min_notice_two_days,
                4320 to appointments_settings_min_notice_three_days,
                10080 to appointments_settings_min_notice_one_week,
            )
        }
    }
}
