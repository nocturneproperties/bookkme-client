package me.bookk.feature.booking.demo.usecase

import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.SetBookingServices
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import kotlin.uuid.Uuid

internal class DemoSetBookingServices(
    private val store: BookingDemoStore,
) : SetBookingServices {
    override suspend fun invoke(
        businessId: Uuid,
        services: List<BookingPreparation.PreparedService>,
    ) {
        store.preparation.value = BookingPreparation(services)
    }
}
