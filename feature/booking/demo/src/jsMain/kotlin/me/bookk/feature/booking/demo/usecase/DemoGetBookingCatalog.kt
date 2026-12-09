package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.GetBookingCatalog
import me.bookk.feature.booking.domain.api.entity.BookingCatalog
import kotlin.uuid.Uuid

internal class DemoGetBookingCatalog(
    private val store: BookingDemoStore,
) : GetBookingCatalog {
    override fun flow(businessId: Uuid): Flow<BookingCatalog> {
        return store.catalog
    }

    override suspend fun refresh(businessId: Uuid): BookingCatalog {
        return store.catalog.value
    }
}
