package me.bookk.feature.appointments.presentation.screen.settings

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.refreshErrorBanner
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TopBarSize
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

    private var loadedSettings = AppointmentSettings.stub(businessId = businessId)

    val uiState: AppointmentSettingsState = stateFactory.createAppointmentSettingsState().setup()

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
        val appointmentSettings = snapshotState()
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.save.startLoading() },
            call = { updateAppointmentSettings(appointmentSettings) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                loadedSettings = it
                renderSettings(it)
                uiState.notifications.add(
                    PresentationNotification.GlobalMessage(
                        AppointmentsRes.strings.appointments_settings_updated.desc(),
                    ),
                )
            },
            onError = { showSaveError(it) },
            onTerminate = { uiState.save.stopLoading(enable = hasUnsavedChanges()) },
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

    private fun snapshotState(): AppointmentSettings {
        return loadedSettings.copy(
            automaticApproval = uiState.automaticApproval.isChecked,
            automaticCompletion = uiState.automaticCompletion.isChecked,
            onlineBookingPaused = uiState.pauseOnlineBooking.isChecked,
            inBetweenBreakInMinutes =
            uiState.minimalBreak.text.toIntOrNull() ?: DEFAULT_BREAK_MINUTES,
            appointmentNote = uiState.note.text,
            clientReminders = ReminderOffset.entries.filter { uiState.reminder(it).isChecked },
        )
    }

    private fun hasUnsavedChanges(): Boolean {
        return snapshotState() != loadedSettings
    }

    private fun renderSaveAvailability() {
        if (uiState.save.isLoading) return
        uiState.save.isEnabled = hasUnsavedChanges()
    }

    private fun renderSettings(settings: AppointmentSettings) {
        with(uiState) {
            automaticApproval.isChecked = settings.automaticApproval
            automaticCompletion.isChecked = settings.automaticCompletion
            pauseOnlineBooking.isChecked = settings.onlineBookingPaused
            note.text = settings.appointmentNote
            minimalBreak.text = settings.inBetweenBreakInMinutes.toString()
        }
        ReminderOffset.entries.forEach {
            uiState.reminder(it).isChecked = it in settings.clientReminders
        }
        renderReminderLimit()
        renderSaveAvailability()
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
        setupMinimalBreak()
        setupNote()
        setupReminders()
        setupSaveButton()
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

    private fun AppointmentSettingsState.setupSaveButton() {
        save.text = DesignSystem.strings.action_save.desc()
        save.isEnabled = false
        save.onClick = weakVMClosure { it.onSaveClick() }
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

    private fun AppointmentSettingsState.setupAppBar() {
        appBar.size = TopBarSize.SMALL
        appBar.title = AppointmentsRes.strings.appointments_settings_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(AppointmentSettingsDestination.Back)
        }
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
    }
}
