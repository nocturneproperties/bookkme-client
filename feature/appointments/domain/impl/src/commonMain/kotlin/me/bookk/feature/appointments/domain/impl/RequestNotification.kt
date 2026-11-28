package me.bookk.feature.appointments.domain.impl

import library.notifications.api.LocalNotificationManager
import kotlin.uuid.Uuid

private const val REQUEST_NOTIFICATION_PREFIX = "appointment_request:"

internal fun LocalNotificationManager.cancelRequestNotification(requestId: Uuid) {
    cancel("$REQUEST_NOTIFICATION_PREFIX$requestId")
}
