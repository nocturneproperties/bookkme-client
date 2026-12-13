package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.GetSentBooking
import me.bookk.feature.booking.domain.api.entity.SentBooking
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest

internal class DemoGetSentBooking(
    private val store: BookingDemoStore,
) : GetSentBooking {
    override fun flow(request: SentBookingRequest): Flow<SentBooking?> {
        return store.sentBooking
    }
}
