package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.update
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.SetBookingSpecialist
import kotlin.uuid.Uuid

internal class DemoSetBookingSpecialist(
    private val store: BookingDemoStore,
) : SetBookingSpecialist {
    override suspend fun invoke(businessId: Uuid, specialistId: Uuid) {
        store.preparation.update {
            it.copy(
                specialistId = specialistId,
                slotStart = it.slotStart.takeIf { _ -> it.specialistId == specialistId },
            )
        }
    }
}
