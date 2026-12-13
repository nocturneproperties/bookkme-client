package me.bookk.feature.analytics.presentation

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBookedAhead
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployee
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequests
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamMember
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTotals
import kotlin.uuid.Uuid

internal val stubToday = LocalDate(2026, 12, 10)
internal val stubMonth = AnalyticsPeriod.Month(2026, Month.DECEMBER)

internal fun uah(value: Long): Money {
    return Money(value, Money.SupportedCurrency.UAH)
}

internal fun stubTotals(
    completed: Int = 10,
    cancelled: Int = 0,
    noShow: Int = 0,
    unresolved: Int = 0,
    scheduled: Int = 0,
    earned: Long = 1000,
    bookedMinutes: Int = 0,
    workingMinutes: Int? = null,
    onlineCount: Int = 0,
): AnalyticsTotals {
    return AnalyticsTotals.empty(Money.SupportedCurrency.UAH, workingMinutes).copy(
        completed = completed,
        cancelled = cancelled,
        noShow = noShow,
        unresolved = unresolved,
        scheduled = scheduled,
        earned = uah(earned),
        bookedMinutes = bookedMinutes,
        onlineCount = onlineCount,
    )
}

internal fun stubFigures(
    period: AnalyticsPeriod = stubMonth,
    current: AnalyticsTotals = stubTotals(),
    previous: AnalyticsTotals = stubTotals(),
    bookedAhead: AnalyticsBookedAhead? = null,
    requests: AnalyticsRequests? = AnalyticsRequests(created = 0, expired = 0),
): AnalyticsFigures {
    return AnalyticsFigures(
        period = period,
        today = stubToday,
        current = current,
        previous = previous,
        bookedAhead = bookedAhead,
        freeMinutesLeft = null,
        requests = requests,
        services = emptyList(),
        servicesNotBooked = emptyList(),
        appointmentsByWeekday = emptyMap(),
        completedByWeekdayHour = emptyMap(),
    )
}

internal fun stubAnalyticsEmployee(
    id: Uuid = Uuid.random(),
    name: String = "Olena",
    lastName: String = "Kovalenko",
    position: Int = 0,
): AnalyticsEmployee {
    return AnalyticsEmployee(
        id = id,
        name = name,
        lastName = lastName,
        label = null,
        position = position,
    )
}

internal fun stubMember(
    employee: AnalyticsEmployee = stubAnalyticsEmployee(),
    current: AnalyticsTotals = stubTotals(),
    revenueShare: Double = 1.0,
): AnalyticsTeamMember {
    return AnalyticsTeamMember(
        employee = employee,
        current = current,
        previous = stubTotals(),
        revenueShare = revenueShare,
    )
}

internal fun stubTeam(
    members: List<AnalyticsTeamMember> = listOf(stubMember()),
    total: AnalyticsTotals = stubTotals(),
): AnalyticsTeam {
    return AnalyticsTeam(members = members, total = total, previousTotal = stubTotals())
}

internal fun stubClientTotals(
    firstVisits: Int = 0,
    lost: Int = 0,
    completedVisits: Int = 0,
    returningVisits: Int = 0,
    active: Int = 0,
    activeAtStart: Int = 0,
    wonBack: Int = 0,
    returnsWithin60Days: Int = 0,
    medianDaysBetweenVisits: Int? = null,
    withAccount: AnalyticsAccountGroup =
        AnalyticsAccountGroup(completed = 0, noShows = 0, clients = 0),
    withoutAccount: AnalyticsAccountGroup =
        AnalyticsAccountGroup(completed = 0, noShows = 0, clients = 0),
): AnalyticsClientTotals {
    return AnalyticsClientTotals(
        firstVisits = firstVisits,
        active = active,
        activeAtStart = activeAtStart,
        lost = lost,
        wonBack = wonBack,
        completedVisits = completedVisits,
        returningVisits = returningVisits,
        returnsWithin60Days = returnsWithin60Days,
        medianDaysBetweenVisits = medianDaysBetweenVisits,
        withAccount = withAccount,
        withoutAccount = withoutAccount,
    )
}

internal fun stubClientsOverview(
    isSynced: Boolean = true,
    current: AnalyticsClientTotals = stubClientTotals(),
    newClients: Int = 0,
): AnalyticsClientsOverview {
    return AnalyticsClientsOverview(
        isSynced = isSynced,
        figures = AnalyticsClientFigures(
            period = stubMonth,
            current = current,
            previous = stubClientTotals(),
            topClients = emptyList(),
            repeatedNoShows = emptyList(),
        ),
        newClients = newClients,
    )
}
