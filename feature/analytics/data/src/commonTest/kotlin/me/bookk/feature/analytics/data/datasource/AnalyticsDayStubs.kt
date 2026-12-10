package me.bookk.feature.analytics.data.datasource

import kotlinx.datetime.LocalDate
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFromNow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequestTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceTotal
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal val stubServiceId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000a1")

internal fun euros(cents: Long): Money {
    return Money(cents, Money.SupportedCurrency.EUR)
}

internal fun stubAnalyticsDay(
    day: LocalDate,
    employeeId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000e1"),
): AnalyticsDay {
    return AnalyticsDay(
        day = day,
        employeeId = employeeId,
        completed = 3,
        cancelled = 1,
        noShow = 1,
        unresolved = 2,
        scheduled = 4,
        earned = euros(15000),
        lost = euros(4000),
        scheduledValue = euros(20000),
        upsellValue = euros(1500),
        upsellVisits = 1,
        bookedMinutes = 300,
        fromNow = AnalyticsFromNow(bookedMinutes = 90, scheduledValue = euros(6000), scheduled = 2),
        onlineCount = 5,
        lastMinuteCancellations = 1,
        leadTimeDays = listOf(AnalyticsBucket(0, 2), AnalyticsBucket(61, 1)),
        completedByHour = listOf(AnalyticsBucket(9, 1), AnalyticsBucket(14, 2)),
        services = listOf(AnalyticsServiceTotal(stubServiceId, 3, euros(13500))),
        requests = AnalyticsRequestTotals(created = 4, expired = 1),
    )
}

internal fun stubSyncedDay(day: LocalDate): AnalyticsSyncedDay {
    return AnalyticsSyncedDay(
        day = day,
        fetchedAt = Instant.parse("2026-12-10T12:00:00Z"),
        hasRequestData = true,
    )
}
