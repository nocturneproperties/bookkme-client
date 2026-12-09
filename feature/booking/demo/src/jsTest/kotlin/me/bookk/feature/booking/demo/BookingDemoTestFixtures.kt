package me.bookk.feature.booking.demo

import library.money.api.Money
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.BookingService
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun stubSample(): BookingDemoSample {
    return BookingDemoSample(
        businessName = "Studio Lina",
        serviceGroups = listOf(
            BookingDemoSample.ServiceGroup(
                name = "Hair",
                services = listOf(
                    BookingDemoSample.Service("Haircut", 45.minutes, stubPrice(3500)),
                    BookingDemoSample.Service("Coloring", 90.minutes, stubPrice(8000)),
                ),
            ),
        ),
        specialists = listOf(
            BookingDemoSample.Specialist("Lina", "Kovalenko"),
            BookingDemoSample.Specialist("Marta", "Nowak"),
        ),
    )
}

internal fun stubOtherSample(): BookingDemoSample {
    return BookingDemoSample(
        businessName = "Lingua",
        serviceGroups = listOf(
            BookingDemoSample.ServiceGroup(
                name = "Lessons",
                services = listOf(
                    BookingDemoSample.Service("Trial lesson", 30.minutes, stubPrice(1000)),
                ),
            ),
        ),
        specialists = listOf(BookingDemoSample.Specialist("Anna", "Bondar")),
    )
}

internal fun stubPrice(cents: Long): Money {
    return Money(cents, Money.SupportedCurrency.EUR)
}

internal fun stubPreparedService(): BookingPreparation.PreparedService {
    return BookingPreparation.PreparedService(
        service = BookingService(Uuid.random(), "Haircut", 45.minutes, stubPrice(3500)),
        quantity = 2,
    )
}

internal class FixedClock(
    private val now: Instant,
) : Clock {
    override fun now(): Instant {
        return now
    }
}
