package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.GetBookingPreparation
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import kotlin.uuid.Uuid

internal class DemoGetBookingPreparation(
    private val store: BookingDemoStore,
) : GetBookingPreparation {
    override fun flow(businessId: Uuid): Flow<BookingPreparation> {
        return store.preparation
    }
}
