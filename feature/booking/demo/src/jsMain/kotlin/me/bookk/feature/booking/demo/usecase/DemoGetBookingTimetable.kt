package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.domain.api.GetBookingTimetable
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import kotlin.uuid.Uuid

internal class DemoGetBookingTimetable(
    private val store: BookingDemoStore,
) : GetBookingTimetable {
    override fun flow(businessId: Uuid): Flow<BookingTimetable> {
        return combine(
            store.catalog,
            store.specialists,
            store.preparation,
        ) { catalog, specialists, preparation ->
            BookingTimetable(
                businessName = catalog.businessName.orEmpty(),
                timeZone = store.timeZone,
                specialist = specialists.firstOrNull { it.id == preparation.specialistId },
                closedWeekdays = store.closedWeekdays,
            )
        }
    }

    override suspend fun refresh(businessId: Uuid) {
    }
}
