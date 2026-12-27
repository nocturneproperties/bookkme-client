package me.bookk.feature.booking.domain.api.entity

import me.bookk.core.domain.entity.BookingReference
import kotlin.uuid.Uuid

data class BookingRequestDetails(
    val id: Uuid,
    val businessId: Uuid,
    val summary: BookingSummary,
    val status: Status,
    val reference: BookingReference? = null,
) {
    enum class Status {
        WAITING_FOR_CONFIRMATION,
        CONFIRMED,
        DECLINED,
        CLOSED,
    }
}
