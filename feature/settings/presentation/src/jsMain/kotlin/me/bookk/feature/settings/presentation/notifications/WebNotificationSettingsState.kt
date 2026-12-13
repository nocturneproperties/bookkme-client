package me.bookk.feature.settings.presentation.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.WebAppBarState
import me.bookk.designsystem.uistate.WebBooleanState
import me.bookk.designsystem.uistate.WebNavigationState
import me.bookk.designsystem.uistate.WebNotificationState
import me.bookk.designsystem.uistate.simple.BannerErrorState

internal class WebNotificationSettingsState : NotificationSettingsState {
    override val appBar = WebAppBarState()
    override val personalAppointments = WebBooleanState()
    override val personalReminders = WebBooleanState()
    override val businessAppointments = WebBooleanState()
    override val businessReminders = WebBooleanState()
    override val businessSchedule = WebBooleanState()
    override var isBusinessSectionVisible by mutableStateOf(false)
    override val emailEnabled = WebBooleanState()
    override val pushNotificationsEnabled = WebBooleanState()
    override val telegramEnabled = WebBooleanState()
    override val notifications = WebNotificationState()
    override var bannerError: BannerErrorState? by mutableStateOf(null)
    override val navigation = WebNavigationState<NotificationSettingsDestinations>()
}
