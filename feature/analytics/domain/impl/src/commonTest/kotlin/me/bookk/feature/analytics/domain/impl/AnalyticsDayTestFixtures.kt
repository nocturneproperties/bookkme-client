package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.LocalDate
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequestTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal val stubEmployeeId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000e1")

internal fun stubAnalyticsDay(
    day: LocalDate,
    employeeId: Uuid = stubEmployeeId,
    requests: AnalyticsRequestTotals? = stubRequestTotals(),
): AnalyticsDay {
    return AnalyticsDay(
        day = day,
        employeeId = employeeId,
        completed = 1,
        cancelled = 0,
        noShow = 0,
        unresolved = 0,
        scheduled = 0,
        earned = Money(5000L, Money.SupportedCurrency.EUR),
        lost = Money(0L, Money.SupportedCurrency.EUR),
        scheduledValue = Money(0L, Money.SupportedCurrency.EUR),
        upsellValue = Money(0L, Money.SupportedCurrency.EUR),
        upsellVisits = 0,
        bookedMinutes = 60,
        fromNow = null,
        onlineCount = 1,
        lastMinuteCancellations = 0,
        leadTimeDays = emptyList(),
        completedByHour = emptyList(),
        services = emptyList(),
        requests = requests,
    )
}

internal fun stubRequestTotals(): AnalyticsRequestTotals {
    return AnalyticsRequestTotals(created = 2, expired = 1)
}

internal fun stubSyncedDay(day: LocalDate, fetchedAt: Instant): AnalyticsSyncedDay {
    return AnalyticsSyncedDay(day = day, fetchedAt = fetchedAt, hasRequestData = true)
}
