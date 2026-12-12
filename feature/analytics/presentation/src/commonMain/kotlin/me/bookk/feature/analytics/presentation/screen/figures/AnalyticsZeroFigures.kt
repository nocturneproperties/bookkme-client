package me.bookk.feature.analytics.presentation.screen.figures

import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequests
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTotals

internal fun AnalyticsFigures.zeroed(): AnalyticsFigures {
    return copy(
        current = current.zeroed(),
        previous = previous.zeroed(),
        bookedAhead = null,
        freeMinutesLeft = null,
        requests = requests?.let {
            AnalyticsRequests(created = 0, expired = it.expired?.let { 0 })
        },
        services = emptyList(),
        servicesNotBooked = emptyList(),
        appointmentsByWeekday = emptyMap(),
        completedByWeekdayHour = emptyMap(),
    )
}

internal fun AnalyticsTeam.zeroed(): AnalyticsTeam {
    return copy(
        members = members.map {
            it.copy(
                current = it.current.zeroed(),
                previous = it.previous.zeroed(),
                revenueShare = 0.0,
            )
        },
        total = total.zeroed(),
        previousTotal = previousTotal.zeroed(),
    )
}

private fun AnalyticsTotals.zeroed(): AnalyticsTotals {
    return AnalyticsTotals.empty(earned.currencyType, workingMinutes)
}
