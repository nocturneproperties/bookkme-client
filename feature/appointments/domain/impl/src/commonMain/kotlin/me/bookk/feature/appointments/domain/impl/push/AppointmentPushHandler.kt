package me.bookk.feature.appointments.domain.impl.push

import library.notifications.api.BUSINESS_ID_PUSH_KEY
import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget
import library.notifications.api.pushUuid

private const val APPOINTMENT_ID_KEY = "appointmentId"

internal class AppointmentPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf(
        "appointment.cancelled_for_deleted_client",
        "appointment.employee_reminder",
    )

    override fun target(data: Map<String, String>): PushTarget? {
        val businessId = data.pushUuid(BUSINESS_ID_PUSH_KEY) ?: return null
        val appointmentId = data.pushUuid(APPOINTMENT_ID_KEY) ?: return null
        return PushTarget.Appointment(businessId = businessId, appointmentId = appointmentId)
    }
}
