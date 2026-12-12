package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import library.money.api.Money
import me.bookk.core.date.days
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTotals
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.employees.domain.api.entity.Employee
import kotlin.time.Instant

internal class AnalyticsSnapshot(
    val period: AnalyticsPeriod,
    private val days: AnalyticsDays,
    val settings: AppointmentSettings?,
    val employees: List<Employee>,
    val now: Instant,
    businessCurrency: Money.SupportedCurrency?,
) {
    private val timeZone = settings?.timeZone ?: TimeZone.currentSystemDefault()
    val today: LocalDate = now.toLocalDateTime(timeZone).date
    val previous: AnalyticsPeriod = period.previous()
    val currency: Money.SupportedCurrency? =
        days.days.firstOrNull()?.earned?.currencyType ?: businessCurrency
    val workingTime: WorkingTime? = settings?.let { WorkingTime(it.schedule, timeZone) }
    val syncedDays = days.syncedDays.associateBy { it.day }

    val isSynced: Boolean
        get() {
            return (previous.start..period.end).days().all { it in syncedDays }
        }

    val isRefreshable: Boolean
        get() {
            return (previous.start..period.end).days().any {
                syncedDays[it]?.needsFetch(now, force = true, timeZone) ?: true
            }
        }

    fun rows(scope: AnalyticsScope, period: AnalyticsPeriod = this.period): List<AnalyticsDay> {
        val range = period.range()
        return days.days.filter { it.day in range && it.isIn(scope) }
    }

    fun employeesIn(scope: AnalyticsScope): List<Employee> {
        return when (scope) {
            AnalyticsScope.Business -> employees.filterNot { it.isSuspended }
            is AnalyticsScope.Employee -> employees.filter { it.id == scope.id }
        }
    }

    fun totals(
        scope: AnalyticsScope,
        currency: Money.SupportedCurrency,
        period: AnalyticsPeriod = this.period,
    ): AnalyticsTotals {
        return rows(scope, period).totals(currency, workingMinutes(scope, period))
    }

    private fun workingMinutes(scope: AnalyticsScope, period: AnalyticsPeriod): Int? {
        val workingTime = workingTime ?: return null
        val schedules = employeesIn(scope).map { it.schedule }
        if (schedules.isEmpty()) return null
        val days = period.range().days()
        return schedules.sumOf { workingTime.minutes(it, days) }
    }
}

internal fun AnalyticsPeriod.range(): ClosedRange<LocalDate> {
    return start..end
}

private fun AnalyticsDay.isIn(scope: AnalyticsScope): Boolean {
    return when (scope) {
        AnalyticsScope.Business -> true
        is AnalyticsScope.Employee -> employeeId == scope.id
    }
}
