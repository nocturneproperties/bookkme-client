package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.GetBookingSpecialists
import me.bookk.feature.booking.domain.api.entity.BookingSpecialist
import kotlin.uuid.Uuid

internal class DemoGetBookingSpecialists(
    private val store: BookingDemoStore,
) : GetBookingSpecialists {
    override fun flow(businessId: Uuid): Flow<List<BookingSpecialist>> {
        return store.specialists
    }

    override suspend fun refresh(businessId: Uuid): List<BookingSpecialist> {
        return store.specialists.value
    }
}
