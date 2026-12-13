package me.bookk.feature.settings.presentation.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.designsystem.components.AnimatedBannerError
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.designsystem.components.SwitchGroup

@Composable
internal fun NotificationSettingsScreen(state: NotificationSettingsState) {
    ObserveNotifications(state = state.notifications)
    Scaffold(
        topBar = {
            AppTopBar(state = state.appBar)
        },
        content = { paddings ->
            Column(Modifier.fillMaxSize().padding(paddings)) {
                AnimatedBannerError(state.bannerError)
                NotificationGroups(state)
            }
        },
    )
}

@Composable
private fun NotificationGroups(state: NotificationSettingsState) {
    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SwitchGroup(
            title = SettingsRes.strings.settings_notifications_channels_header.desc(),
            footer = SettingsRes.strings.settings_notifications_channels_footer.desc(),
            switches = listOf(
                state.emailEnabled,
                state.pushNotificationsEnabled,
                state.telegramEnabled,
            ),
        )
        SwitchGroup(
            title = SettingsRes.strings.settings_notifications_personal_header.desc(),
            switches = listOf(state.personalAppointments, state.personalReminders),
        )
        if (state.isBusinessSectionVisible) {
            SwitchGroup(
                title = SettingsRes.strings.settings_notifications_business_header.desc(),
                footer = SettingsRes.strings.settings_notifications_business_footer.desc(),
                switches = listOf(
                    state.businessAppointments,
                    state.businessReminders,
                    state.businessSchedule,
                ),
            )
        }
    }
}
