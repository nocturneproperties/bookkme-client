package me.bookk.feature.appointments.presentation.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.designsystem.components.AnimatedBannerError
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.RowGroup
import me.bookk.designsystem.components.SingleSelectRow
import me.bookk.designsystem.components.SwitchGroup
import me.bookk.designsystem.components.SwitchRow
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.components.TextFieldRow
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode

@Composable
internal fun AppointmentSettingsScreen(state: AppointmentSettingsState) {
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = { AppTopBar(state = state.appBar) },
    ) { paddingValues ->
        Column(Modifier.fillMaxSize().padding(paddingValues)) {
            AnimatedBannerError(state.bannerError)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                OnlineBookingSettings(state)
                ClientNote(state)
                AppointmentsSettings(state)
                ClientReminders(state)
            }
        }
    }
}

@Composable
private fun OnlineBookingSettings(state: AppointmentSettingsState) {
    RowGroup(
        title = AppointmentsRes.strings.appointments_settings_online_booking.desc(),
        rows = listOf(
            { SwitchRow(state.automaticApproval) },
            { SingleSelectRow(state.bookingLimit) },
            { SingleSelectRow(state.minNotice) },
            { SwitchRow(state.pauseOnlineBooking) },
        ),
    )
}

@Composable
private fun ClientNote(state: AppointmentSettingsState) {
    Column {
        Header(AppointmentsRes.strings.appointments_settings_note_header.desc().localized())
        TextField(state.note, minLines = 3)
    }
}

@Composable
private fun AppointmentsSettings(state: AppointmentSettingsState) {
    RowGroup(
        title = AppointmentsRes.strings.appointments_settings_appointments.desc(),
        rows = listOf(
            { TextFieldRow(state.minimalBreak) },
            { SwitchRow(state.automaticCompletion) },
        ),
    )
}

@Composable
private fun ClientReminders(state: AppointmentSettingsState) {
    SwitchGroup(
        title = AppointmentsRes.strings.appointments_settings_reminders_header.desc(),
        footer = AppointmentsRes.strings.appointments_settings_reminders_footer.desc(),
        switches = listOf(
            state.reminderOneHour,
            state.reminderTwoHours,
            state.reminderOneDay,
            state.reminderTwoDays,
        ),
    )
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        AppointmentSettingsScreen(previewState())
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        AppointmentSettingsScreen(previewState())
    }
}

private fun previewState(): AppointmentSettingsState {
    val strings = AppointmentsRes.strings
    return AndroidAppointmentSettingsState().apply {
        appBar.title = strings.appointments_settings_title.desc()
        automaticApproval.text = strings.appointments_settings_automatic_approval.desc()
        bookingLimit.textField.label = strings.appointments_settings_booking_limit.desc()
        bookingLimit.textField.supportingTextRes =
            strings.appointments_settings_booking_limit_footer.desc()
        bookingLimit.textField.text = "Up to 2 months ahead"
        minNotice.textField.label = strings.appointments_settings_min_notice.desc()
        minNotice.textField.supportingTextRes =
            strings.appointments_settings_min_notice_footer.desc()
        minNotice.textField.text = "2 hours"
        pauseOnlineBooking.text = strings.appointments_settings_pause_online_booking.desc()
        pauseOnlineBooking.supportingTextRes =
            strings.appointments_settings_pause_online_booking_footer.desc()
        note.placeholder = strings.appointments_settings_note_placeholder.desc()
        minimalBreak.label = strings.appointments_settings_minimal_break.desc()
        minimalBreak.supportingTextRes = strings.appointments_settings_break_footer.desc()
        minimalBreak.suffix = DesignSystem.strings.common_min.desc()
        minimalBreak.text = "10"
        automaticCompletion.text = strings.appointments_settings_automatic_completion.desc()
        automaticCompletion.supportingTextRes =
            strings.appointments_settings_automatic_completion_footer.desc()
        reminderOneHour.text = strings.appointments_settings_reminder_one_hour.desc()
        reminderTwoHours.text = strings.appointments_settings_reminder_two_hours.desc()
        reminderOneDay.text = strings.appointments_settings_reminder_one_day.desc()
        reminderTwoDays.text = strings.appointments_settings_reminder_two_days.desc()
    }
}
