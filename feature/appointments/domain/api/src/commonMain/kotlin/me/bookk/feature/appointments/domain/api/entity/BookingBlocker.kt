package me.bookk.feature.appointments.domain.api.entity

import kotlin.time.Duration

data class BookingBlocker(
    val appointment: Appointment,
    val reason: Reason,
    val breakTime: Duration?,
) {
    enum class Reason {
        TIME_TAKEN,
        TOO_CLOSE_AFTER,
        TOO_CLOSE_BEFORE,
    }
}
