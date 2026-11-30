package me.bookk.feature.appointments.domain.api

import kotlin.uuid.Uuid

interface DismissAppointmentRequestNotification {
    operator fun invoke(requestId: Uuid)
}
