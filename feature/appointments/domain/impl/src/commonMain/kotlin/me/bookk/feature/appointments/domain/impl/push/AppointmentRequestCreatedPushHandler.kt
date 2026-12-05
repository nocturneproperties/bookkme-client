package me.bookk.feature.appointments.domain.impl.push

import library.notifications.api.BUSINESS_ID_PUSH_KEY
import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget
import library.notifications.api.pushUuid

internal class AppointmentRequestCreatedPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf("appointment.request_created")

    override fun target(data: Map<String, String>): PushTarget? {
        return data.pushUuid(BUSINESS_ID_PUSH_KEY)?.let { PushTarget.AppointmentRequests(it) }
    }
}
