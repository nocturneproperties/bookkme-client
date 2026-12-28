package me.bookk.feature.appointments.data.mapping

import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag

internal fun AppointmentFeatureFlag.flagName(): String {
    return when (this) {
        AppointmentFeatureFlag.BOOKING_SUBSCRIPTION -> "booking_subscription"
    }
}
