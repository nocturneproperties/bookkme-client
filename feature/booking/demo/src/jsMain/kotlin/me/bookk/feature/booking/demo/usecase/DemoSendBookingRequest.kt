package me.bookk.feature.booking.demo.usecase

import kotlinx.datetime.toLocalDateTime
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.SendBookingRequest
import me.bookk.feature.booking.domain.api.SendBookingRequest.Error
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.SentBooking
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class DemoSendBookingRequest(
    private val store: BookingDemoStore,
) : SendBookingRequest {
    override suspend fun invoke(businessId: Uuid, note: String): SentBookingRequest {
        val preparation = store.preparation.value
        val specialistId = preparation.specialistId ?: throw Error.SelectionIncomplete()
        val start = preparation.slotStart ?: throw Error.SelectionIncomplete()
        if (preparation.services.isEmpty()) throw Error.SelectionIncomplete()
        store.sentBooking.value = preparation.sentBooking(start)
        store.preparation.value = BookingPreparation(services = emptyList())
        return SentBookingRequest(businessId, specialistId, start)
    }

    private fun BookingPreparation.sentBooking(start: Instant): SentBooking {
        return SentBooking(
            id = Uuid.random(),
            startsAt = start.toLocalDateTime(store.timeZone),
            endsAt = (start + totalDuration()).toLocalDateTime(store.timeZone),
            services = services.map { SentBooking.BookedService(it.service.name, it.quantity) },
            status = SentBooking.Status.WAITING_FOR_CONFIRMATION,
        )
    }

    private fun BookingPreparation.totalDuration(): Duration {
        return services.fold(Duration.ZERO) { total, prepared ->
            total + prepared.service.duration * prepared.quantity
        }
    }
}
