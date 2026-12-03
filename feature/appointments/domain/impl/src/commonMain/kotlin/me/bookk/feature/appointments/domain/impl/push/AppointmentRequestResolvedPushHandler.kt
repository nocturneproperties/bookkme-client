package me.bookk.feature.appointments.domain.impl.push

import library.notifications.api.DataPushHandler
import me.bookk.feature.appointments.domain.api.DismissAppointmentRequestNotification
import kotlin.uuid.Uuid

private const val APPOINTMENT_REQUEST_ID_KEY = "appointmentRequestId"

internal class AppointmentRequestResolvedPushHandler(
    private val dismissNotification: DismissAppointmentRequestNotification,
) : DataPushHandler {

    override val type: String = "appointment.request_resolved"

    override fun handle(data: Map<String, String>) {
        data[APPOINTMENT_REQUEST_ID_KEY]
            ?.let { Uuid.parseOrNull(it) }
            ?.let { dismissNotification(it) }
    }
}
