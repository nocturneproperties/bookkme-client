package me.bookk.feature.appointments.domain.api.entity

import me.bookk.core.domain.entity.BookingReference
import kotlin.uuid.Uuid

data class AppointmentHistoryQuery(
    val businessId: Uuid,
    val search: String? = null,
    val filter: AppointmentHistoryFilter = AppointmentHistoryFilter(),
) {

    val reference: BookingReference?
        get() {
            return search?.let { BookingReference.parse(it) }
        }
}
