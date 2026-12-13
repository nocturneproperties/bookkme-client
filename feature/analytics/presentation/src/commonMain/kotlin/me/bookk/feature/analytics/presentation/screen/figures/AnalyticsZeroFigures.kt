package me.bookk.feature.analytics.presentation.screen.figures

import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsOverview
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

internal fun AnalyticsClientsOverview.zeroed(): AnalyticsClientsOverview {
    return copy(figures = figures.zeroed(), newClients = 0)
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

internal fun AnalyticsClientFigures.zeroed(): AnalyticsClientFigures {
    return copy(
        current = zeroClientTotals(),
        previous = zeroClientTotals(),
        topClients = emptyList(),
        repeatedNoShows = emptyList(),
    )
}

private fun AnalyticsTotals.zeroed(): AnalyticsTotals {
    return AnalyticsTotals.empty(earned.currencyType, workingMinutes)
}

private fun zeroClientTotals(): AnalyticsClientTotals {
    return AnalyticsClientTotals(
        firstVisits = 0,
        active = 0,
        activeAtStart = 0,
        lost = 0,
        wonBack = 0,
        completedVisits = 0,
        returningVisits = 0,
        returnsWithin60Days = 0,
        medianDaysBetweenVisits = null,
        withAccount = zeroAccountGroup(),
        withoutAccount = zeroAccountGroup(),
    )
}

private fun zeroAccountGroup(): AnalyticsAccountGroup {
    return AnalyticsAccountGroup(completed = 0, noShows = 0, clients = 0)
}
