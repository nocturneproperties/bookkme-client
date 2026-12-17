package me.bookk.feature.appointments.presentation.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AnimatedBannerError
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.components.StateSwitch
import me.bookk.designsystem.components.SwitchGroup
import me.bookk.designsystem.components.TextField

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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                RequestsSettings(state)
                ClientReminders(state)

                ActionButton(
                    state.save,
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun RequestsSettings(state: AppointmentSettingsState) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Header(AppointmentsRes.strings.appointments_settings_requests.desc().localized())
            StateSwitch(state.automaticApproval, modifier = Modifier.fillMaxWidth())
            StateSwitch(state.automaticCompletion, modifier = Modifier.fillMaxWidth())
            StateSwitch(state.pauseOnlineBooking, modifier = Modifier.fillMaxWidth())
        }
        SingleSelectField(state.bookingLimit)
        TextField(state.minimalBreak)
        Column {
            Header(AppointmentsRes.strings.appointments_settings_note_header.desc().localized())
            TextField(state.note, minLines = 3)
        }
    }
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
