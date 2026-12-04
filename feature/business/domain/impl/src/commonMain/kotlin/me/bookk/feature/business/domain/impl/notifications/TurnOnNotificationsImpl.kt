package me.bookk.feature.business.domain.impl.notifications

import library.permissions.api.PermissionManager
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType
import me.bookk.feature.business.domain.api.notifications.TurnOnNotifications
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import me.bookk.feature.settings.domain.api.UpdateNotificationSettings

internal class TurnOnNotificationsImpl(
    private val permissionManager: PermissionManager,
    private val getNotificationSettings: GetNotificationSettings,
    private val updateNotificationSettings: UpdateNotificationSettings,
) : TurnOnNotifications {

    override suspend fun invoke() {
        if (!isPermissionGranted()) throw TurnOnNotifications.Error.PermissionDenied()
        turnOnAppointmentPushes()
    }

    private suspend fun isPermissionGranted(): Boolean {
        val type = PermissionType.NOTIFICATIONS
        return permissionManager.status(type) == PermissionStatus.GRANTED ||
            permissionManager.requestPermission(type)
    }

    private suspend fun turnOnAppointmentPushes() {
        val settings = getNotificationSettings.refresh()
        if (!settings.hasAppointmentPushes()) {
            updateNotificationSettings(settings.withAppointmentPushes())
        }
    }
}
