package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.update
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.SetBookingSlot
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class DemoSetBookingSlot(
    private val store: BookingDemoStore,
) : SetBookingSlot {
    override suspend fun invoke(businessId: Uuid, start: Instant) {
        store.preparation.update { it.copy(slotStart = start) }
    }
}
