package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import library.money.api.Money
import me.bookk.core.date.days
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBookedAhead
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFromNow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequests
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsService
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceFigure
import me.bookk.feature.services.domain.api.service.entity.Service

internal fun AnalyticsSnapshot.figures(
    scope: AnalyticsScope,
    services: List<Service>,
): AnalyticsFigures? {
    val currency = currency ?: return null
    val rows = rows(scope)
    val serviceFigures = rows.serviceFigures(currency, services)
    return AnalyticsFigures(
        period = period,
        today = today,
        current = totals(scope, currency),
        previous = totals(scope, currency, previous),
        bookedAhead = bookedAhead(rows, currency),
        freeMinutesLeft = freeMinutesLeft(scope, rows),
        requests = requests(rows),
        services = serviceFigures,
        servicesNotBooked = servicesNotBooked(scope, services, serviceFigures),
        appointmentsByWeekday = rows.appointmentsByWeekday(),
        completedByWeekdayHour = rows.completedByWeekdayHour(),
    )
}

private fun AnalyticsSnapshot.bookedAhead(
    rows: List<AnalyticsDay>,
    currency: Money.SupportedCurrency,
): AnalyticsBookedAhead? {
    if (period.end < today) return null
    val remaining = rows.mapNotNull { it.remaining(today) }
    return AnalyticsBookedAhead(
        value = Money(remaining.sumOf { it.scheduledValue.value }, currency),
        appointments = remaining.sumOf { it.scheduled },
    )
}

private fun AnalyticsSnapshot.freeMinutesLeft(
    scope: AnalyticsScope,
    rows: List<AnalyticsDay>,
): Int? {
    val workingTime = workingTime ?: return null
    val schedules = employeesIn(scope).map { it.schedule }
    if (period.end < today || schedules.isEmpty()) return null
    val remainingDays = (maxOf(today, period.start)..period.end).days()
    val working = schedules.sumOf { workingTime.minutes(it, remainingDays, after = now) }
    val booked = rows.mapNotNull { it.remaining(today) }.sumOf { it.bookedMinutes }
    return (working - booked).coerceAtLeast(0)
}

private fun AnalyticsDay.remaining(today: LocalDate): AnalyticsFromNow? {
    return when {
        day == today -> fromNow
        day > today -> AnalyticsFromNow(bookedMinutes, scheduledValue, scheduled)
        else -> null
    }
}

private fun AnalyticsSnapshot.requests(rows: List<AnalyticsDay>): AnalyticsRequests? {
    val hasRequestData = period.range().days().all { syncedDays[it]?.hasRequestData == true }
    if (!hasRequestData) return null
    val totals = rows.mapNotNull { it.requests }
    val isAutoApproved = settings?.automaticApproval == true
    return AnalyticsRequests(
        created = totals.sumOf { it.created },
        expired = if (isAutoApproved) null else totals.sumOf { it.expired },
    )
}

private fun List<AnalyticsDay>.serviceFigures(
    currency: Money.SupportedCurrency,
    services: List<Service>,
): List<AnalyticsServiceFigure> {
    val names = services.associate { it.id to it.name }
    val totals = flatMap { it.services }.groupBy { it.serviceId }
    val revenue = totals.values.flatten().sumOf { it.revenue.value }
    return totals.map { (serviceId, rows) ->
        val serviceRevenue = rows.sumOf { it.revenue.value }
        AnalyticsServiceFigure(
            serviceId = serviceId,
            name = names[serviceId],
            completed = rows.sumOf { it.completed },
            revenue = Money(serviceRevenue, currency),
            share = if (revenue > 0) serviceRevenue.toDouble() / revenue else 0.0,
        )
    }.sortedWith(
        compareByDescending<AnalyticsServiceFigure> {
            it.revenue.value
        }.thenByDescending { it.completed },
    )
}

private fun AnalyticsSnapshot.servicesNotBooked(
    scope: AnalyticsScope,
    services: List<Service>,
    booked: List<AnalyticsServiceFigure>,
): List<AnalyticsService> {
    val bookedIds = booked.filter { it.completed > 0 }.map { it.serviceId }.toSet()
    val offered = when (scope) {
        AnalyticsScope.Business -> services
        is AnalyticsScope.Employee -> employeesIn(scope).flatMap { it.services }
    }
    return offered
        .filterNot { it.id in bookedIds }
        .map { AnalyticsService(it.id, it.name) }
}

private fun List<AnalyticsDay>.appointmentsByWeekday(): Map<DayOfWeek, Int> {
    val byWeekday = groupBy { it.day.dayOfWeek }
    return DayOfWeek.entries.associateWith { weekday ->
        byWeekday[weekday].orEmpty().sumOf {
            it.completed + it.scheduled + it.noShow + it.unresolved
        }
    }
}

private fun List<AnalyticsDay>.completedByWeekdayHour(): Map<DayOfWeek, Map<Int, Int>> {
    return groupBy { it.day.dayOfWeek }.mapValues { (_, rows) ->
        rows.flatMap { it.completedByHour }
            .groupBy({ it.start }, { it.count })
            .mapValues { (_, counts) -> counts.sum() }
    }
}
