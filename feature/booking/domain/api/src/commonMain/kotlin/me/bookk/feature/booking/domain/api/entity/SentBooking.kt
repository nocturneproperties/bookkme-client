package me.bookk.feature.booking.domain.api.entity

import kotlinx.datetime.LocalDateTime
import library.money.api.Money
import kotlin.uuid.Uuid

data class SentBooking(
    val id: Uuid,
    val startsAt: LocalDateTime,
    val endsAt: LocalDateTime,
    val specialistName: String,
    val serviceGroups: List<ServiceGroup>,
    val total: Money,
    val status: Status,
) {
    data class ServiceGroup(
        val name: String,
        val services: List<BookedService>,
    )

    data class BookedService(
        val name: String,
        val quantity: Int,
    )

    enum class Status {
        WAITING_FOR_CONFIRMATION,
        CONFIRMED,
    }
}
