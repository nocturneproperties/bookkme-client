package me.bookk.feature.appointments.domain.impl

import library.notifications.api.LocalNotificationManager
import me.bookk.feature.appointments.domain.api.DismissAppointmentRequestNotification
import kotlin.uuid.Uuid

internal class DismissAppointmentRequestNotificationImpl(
    private val notificationManager: LocalNotificationManager,
) : DismissAppointmentRequestNotification {

    override fun invoke(requestId: Uuid) {
        notificationManager.cancelRequestNotification(requestId)
    }
}
