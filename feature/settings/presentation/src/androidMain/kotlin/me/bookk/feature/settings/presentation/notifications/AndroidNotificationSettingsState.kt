package me.bookk.feature.settings.presentation.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.BannerErrorState

internal class AndroidNotificationSettingsState : NotificationSettingsState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val personalAppointments: BooleanState = AndroidBooleanState()
    override val personalReminders: BooleanState = AndroidBooleanState()
    override val businessAppointments: BooleanState = AndroidBooleanState()
    override val businessReminders: BooleanState = AndroidBooleanState()
    override val businessSchedule: BooleanState = AndroidBooleanState()
    override var isBusinessSectionVisible: Boolean by mutableStateOf(false)
    override val emailEnabled: BooleanState = AndroidBooleanState()
    override val pushNotificationsEnabled: BooleanState = AndroidBooleanState()
    override val telegramEnabled: BooleanState = AndroidBooleanState()
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override var bannerError: BannerErrorState? by mutableStateOf(null)
    override val navigation: NavigationState<NotificationSettingsDestinations> =
        AndroidNavigationState()
}
