package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsNoShowClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTopClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus
import kotlin.uuid.Uuid

internal class AnalyticsClientCalculation(
    private val visits: List<AnalyticsVisit>,
    private val scheduledClientIds: Set<Uuid>,
    private val today: LocalDate,
) {
    private val completedDays: Map<Uuid, List<LocalDate>> = visits
        .filter { it.status == AnalyticsVisitStatus.COMPLETED }
        .groupBy({ it.clientId }, { it.day })
        .mapValues { (_, days) -> days.sorted() }

    fun figures(period: AnalyticsPeriod): AnalyticsClientFigures {
        return AnalyticsClientFigures(
            period = period,
            current = totals(period.range()),
            previous = totals(period.previous().range()),
            topClients = topClients(period.range()),
            repeatedNoShows = repeatedNoShows(),
        )
    }

    private fun totals(range: ClosedRange<LocalDate>): AnalyticsClientTotals {
        val returnGaps = returnGaps(range)
        return AnalyticsClientTotals(
            firstVisits = completedDays.values.count { it.first() in range },
            active = activeOn(minOf(range.endInclusive, today)),
            activeAtStart = activeOn(range.start.minus(1, DateTimeUnit.DAY)),
            lost = lost(range),
            wonBack = returnGaps.count { it > DAYS_ACTIVE },
            completedVisits = completedDays.values.sumOf { days -> days.count { it in range } },
            returningVisits = returnGaps.size,
            returnsWithin60Days = returnGaps.count { it <= DAYS_TO_RETURN },
            medianDaysBetweenVisits = returnGaps.sorted().getOrNull((returnGaps.size - 1) / 2),
            withAccount = accountGroup(range, hasAccount = true),
            withoutAccount = accountGroup(range, hasAccount = false),
        )
    }

    private fun returnGaps(range: ClosedRange<LocalDate>): List<Int> {
        return completedDays.values.flatMap { days ->
            days.zipWithNext()
                .filter { (_, next) -> next in range }
                .map { (previous, next) -> previous.daysUntil(next) }
        }
    }

    private fun activeOn(day: LocalDate): Int {
        val activeSince = day.minus(DAYS_ACTIVE, DateTimeUnit.DAY)
        return completedDays.values.count { days -> days.any { it in activeSince..day } }
    }

    private fun lost(range: ClosedRange<LocalDate>): Int {
        val lostDays = range.start..minOf(range.endInclusive, today)
        return completedDays.count { (clientId, days) ->
            val lapsedBeforeReturning = days.zipWithNext().any { (visit, next) ->
                visit.daysUntil(next) > DAYS_ACTIVE && visit.lostOn() in lostDays
            }
            val lapsedAfterLastVisit =
                clientId !in scheduledClientIds && days.last().lostOn() in lostDays
            lapsedBeforeReturning || lapsedAfterLastVisit
        }
    }

    private fun accountGroup(
        range: ClosedRange<LocalDate>,
        hasAccount: Boolean,
    ): AnalyticsAccountGroup {
        val group = visits.filter { it.day in range && it.hasAccount == hasAccount }
        val completed = group.filter { it.status == AnalyticsVisitStatus.COMPLETED }
        return AnalyticsAccountGroup(
            completed = completed.size,
            noShows = group.count { it.status == AnalyticsVisitStatus.NO_SHOW },
            clients = completed.distinctBy { it.clientId }.size,
        )
    }

    private fun topClients(range: ClosedRange<LocalDate>): List<AnalyticsTopClient> {
        return visits
            .filter { it.status == AnalyticsVisitStatus.COMPLETED && it.day in range }
            .groupBy { it.clientId }
            .map { (clientId, clientVisits) ->
                AnalyticsTopClient(
                    clientId = clientId,
                    visits = clientVisits.size,
                    revenue = Money(
                        clientVisits.sumOf { it.finalPrice.value },
                        clientVisits.first().finalPrice.currencyType,
                    ),
                    hasAccount = clientVisits.maxBy { it.day }.hasAccount,
                )
            }
            .sortedWith(
                compareByDescending<AnalyticsTopClient> { it.visits }
                    .thenByDescending { it.revenue.value },
            )
    }

    private fun repeatedNoShows(): List<AnalyticsNoShowClient> {
        return visits
            .filter { it.status == AnalyticsVisitStatus.NO_SHOW }
            .groupBy { it.clientId }
            .filterValues { it.size >= REPEATED_NO_SHOWS }
            .map { (clientId, noShows) ->
                AnalyticsNoShowClient(clientId, noShows.size, noShows.maxOf { it.day })
            }
            .sortedWith(
                compareByDescending<AnalyticsNoShowClient> { it.noShows }
                    .thenByDescending { it.lastNoShow },
            )
    }

    private fun LocalDate.lostOn(): LocalDate {
        return plus(DAYS_ACTIVE + 1, DateTimeUnit.DAY)
    }

    private companion object {
        const val DAYS_ACTIVE = 90
        const val DAYS_TO_RETURN = 60
        const val REPEATED_NO_SHOWS = 2
    }
}
