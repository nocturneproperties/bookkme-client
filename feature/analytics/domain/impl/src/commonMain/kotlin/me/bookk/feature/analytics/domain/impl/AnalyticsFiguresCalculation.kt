package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.plus
import library.money.api.Money
import me.bookk.core.date.days
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBookedAhead
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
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
    val ahead = rows.filter { it.day > today }
    val fromNow = rows.mapNotNull { row -> row.fromNow.takeIf { row.day == today } }
    return AnalyticsBookedAhead(
        value = Money(
            ahead.sumOf {
                it.scheduledValue.value
            } + fromNow.sumOf { it.scheduledValue.value },
            currency,
        ),
        appointments = ahead.sumOf { it.scheduled } + fromNow.sumOf { it.scheduled },
    )
}

private fun AnalyticsSnapshot.freeMinutesLeft(
    scope: AnalyticsScope,
    rows: List<AnalyticsDay>,
): Int? {
    val workingTime = workingTime ?: return null
    val schedules = employeesIn(scope).map { it.schedule }
    if (period.end < today || schedules.isEmpty()) return null
    val laterDays = (maxOf(today.plus(1, DateTimeUnit.DAY), period.start)..period.end).days()
    val working = schedules.sumOf { schedule ->
        val todayMinutes = if (today >= period.start) {
            workingTime.minutesAfter(schedule, today, now)
        } else {
            0
        }
        todayMinutes + workingTime.minutes(schedule, laterDays)
    }
    val booked = rows.sumOf { row ->
        when {
            row.day == today -> row.fromNow?.bookedMinutes ?: 0
            row.day > today -> row.bookedMinutes
            else -> 0
        }
    }
    return (working - booked).coerceAtLeast(0)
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
        rows.flatMap { it.completedByHour }.merged().associate { it.start to it.count }
    }
}
