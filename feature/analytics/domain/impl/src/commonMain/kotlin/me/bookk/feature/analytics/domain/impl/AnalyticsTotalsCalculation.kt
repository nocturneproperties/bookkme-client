package me.bookk.feature.analytics.domain.impl

import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTotals

internal fun List<AnalyticsDay>.totals(
    currency: Money.SupportedCurrency,
    workingMinutes: Int?,
): AnalyticsTotals {
    return AnalyticsTotals(
        completed = sumOf { it.completed },
        cancelled = sumOf { it.cancelled },
        noShow = sumOf { it.noShow },
        unresolved = sumOf { it.unresolved },
        scheduled = sumOf { it.scheduled },
        earned = sumMoney(currency) { it.earned },
        lost = sumMoney(currency) { it.lost },
        upsellValue = sumMoney(currency) { it.upsellValue },
        upsellVisits = sumOf { it.upsellVisits },
        bookedMinutes = sumOf { it.bookedMinutes },
        workingMinutes = workingMinutes,
        onlineCount = sumOf { it.onlineCount },
        lastMinuteCancellations = sumOf { it.lastMinuteCancellations },
        leadTimeDays = flatMap { it.leadTimeDays }.merged(),
    )
}

internal fun List<AnalyticsDay>.sumMoney(
    currency: Money.SupportedCurrency,
    amount: (AnalyticsDay) -> Money,
): Money {
    return Money(sumOf { amount(it).value }, currency)
}

internal fun List<AnalyticsBucket>.merged(): List<AnalyticsBucket> {
    return groupBy { it.start }
        .map { (start, buckets) -> AnalyticsBucket(start, buckets.sumOf { it.count }) }
        .sortedBy { it.start }
}
