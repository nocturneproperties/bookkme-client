package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.GetBookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import kotlin.uuid.Uuid

internal class DemoGetBookingBusiness(
    private val store: BookingDemoStore,
) : GetBookingBusiness {
    override fun flow(businessId: Uuid): Flow<BookingBusiness?> {
        return store.business
    }

    override suspend fun refresh(businessId: Uuid) {
    }
}
