package me.bookk.feature.booking.demo.usecase

import kotlinx.datetime.toLocalDateTime
import library.money.api.Money
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.SendBookingRequest
import me.bookk.feature.booking.domain.api.SendBookingRequest.Error
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.SentBooking
import me.bookk.feature.booking.domain.api.entity.SentBooking.BookedService
import me.bookk.feature.booking.domain.api.entity.SentBooking.ServiceGroup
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
        store.sentBooking.value = preparation.sentBooking(specialistId, start)
        store.preparation.value = BookingPreparation(services = emptyList())
        return SentBookingRequest(businessId, specialistId, start)
    }

    private fun BookingPreparation.sentBooking(specialistId: Uuid, start: Instant): SentBooking {
        return SentBooking(
            id = Uuid.random(),
            startsAt = start.toLocalDateTime(store.timeZone),
            endsAt = (start + totalDuration()).toLocalDateTime(store.timeZone),
            specialistName = specialistName(specialistId),
            serviceGroups = serviceGroups(),
            total = totalPrice(),
            status = SentBooking.Status.WAITING_FOR_CONFIRMATION,
        )
    }

    private fun BookingPreparation.totalDuration(): Duration {
        return services.fold(Duration.ZERO) { total, prepared ->
            total + prepared.service.duration * prepared.quantity
        }
    }

    private fun specialistName(specialistId: Uuid): String {
        val specialist = store.specialists.value.firstOrNull { it.id == specialistId }
        return specialist?.let { "${it.name} ${it.lastName}" }.orEmpty()
    }

    private fun BookingPreparation.serviceGroups(): List<ServiceGroup> {
        return services.groupBy { groupName(it.service.id) }.map { (name, prepared) ->
            ServiceGroup(name, prepared.map { BookedService(it.service.name, it.quantity) })
        }
    }

    private fun groupName(serviceId: Uuid): String {
        val group = store.catalog.value.groups.firstOrNull { group ->
            group.services.any { it.id == serviceId }
        }
        return group?.name.orEmpty()
    }

    private fun BookingPreparation.totalPrice(): Money {
        return services.map { it.service.price * it.quantity }
            .reduce { total, price -> total + price }
    }
}
