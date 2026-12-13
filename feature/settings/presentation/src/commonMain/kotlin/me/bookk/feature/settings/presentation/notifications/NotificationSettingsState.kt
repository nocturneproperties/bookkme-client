package me.bookk.feature.settings.presentation.notifications

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.BannerErrorState

interface NotificationSettingsState {
    val appBar: AppBarState
    val personalAppointments: BooleanState
    val personalReminders: BooleanState
    val businessAppointments: BooleanState
    val businessReminders: BooleanState
    val businessSchedule: BooleanState
    var isBusinessSectionVisible: Boolean
    val emailEnabled: BooleanState
    val pushNotificationsEnabled: BooleanState
    val telegramEnabled: BooleanState
    val notifications: PresentationNotificationState
    var bannerError: BannerErrorState?
    val navigation: NavigationState<NotificationSettingsDestinations>
}
