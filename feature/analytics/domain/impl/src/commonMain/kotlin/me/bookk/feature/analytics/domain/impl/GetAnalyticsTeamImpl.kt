package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import library.money.api.Money
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployee
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamMember
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class GetAnalyticsTeamImpl(
    private val getAnalyticsDays: GetAnalyticsDays,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val getEmployees: GetEmployees,
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val clock: Clock,
) : GetAnalyticsTeam {

    override fun flow(businessId: Uuid, period: AnalyticsPeriod): Flow<AnalyticsTeamReport> {
        return combine(
            getAnalyticsDays.flow(businessId, period.previous().start, period.end),
            getAppointmentSettings.flow(businessId),
            getEmployees.flow(),
            observeUserBusinessesChanges.businessCurrency(businessId),
        ) { days, settings, employees, currency ->
            val snapshot = snapshot(businessId, period, days, settings, employees, currency)
            AnalyticsTeamReport(snapshot.isSynced, snapshot.team())
        }
    }

    override suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean) {
        runSuspendCatching {
            getAnalyticsDays.refresh(businessId, period.previous().start, period.end, force)
        }
            .onFailure {
                if (it is GetAnalyticsDays.Error.AccessDenied) {
                    throw GetAnalyticsTeam.Error.AccessDenied()
                }
            }
            .getOrThrow()
    }

    private fun snapshot(
        businessId: Uuid,
        period: AnalyticsPeriod,
        days: AnalyticsDays,
        settings: AppointmentSettings?,
        employees: List<Employee>,
        currency: Money.SupportedCurrency?,
    ): AnalyticsSnapshot {
        return AnalyticsSnapshot(
            period = period,
            days = days,
            settings = settings,
            employees = employees.filter { it.businessId == businessId },
            now = clock.now(),
            businessCurrency = currency,
        )
    }
}

private fun AnalyticsSnapshot.team(): AnalyticsTeam? {
    val currency = currency ?: return null
    val total = totals(AnalyticsScope.Business, currency)

    return AnalyticsTeam(
        members = members(currency, total.earned),
        total = total,
        previousTotal = totals(AnalyticsScope.Business, currency, previous),
    )
}

private fun AnalyticsSnapshot.members(
    currency: Money.SupportedCurrency,
    totalEarned: Money,
): List<AnalyticsTeamMember> {
    val positions = positions()
    return employees
        .mapNotNull { employee ->
            member(employee, currency, positions.getValue(employee.id), totalEarned)
                .takeIf { !employee.isSuspended || it.current.earned.value > 0 }
        }
        .sortedWith(
            compareByDescending<AnalyticsTeamMember> { it.current.earned.value }
                .thenBy { it.employee.position },
        )
}

private fun AnalyticsSnapshot.positions(): Map<Uuid, Int> {
    return employees
        .sortedBy { it.createdAt }
        .mapIndexed { index, employee -> employee.id to index }
        .toMap()
}

private fun AnalyticsSnapshot.member(
    employee: Employee,
    currency: Money.SupportedCurrency,
    position: Int,
    totalEarned: Money,
): AnalyticsTeamMember {
    val scope = AnalyticsScope.Employee(employee.id)
    val current = totals(scope, currency)
    return AnalyticsTeamMember(
        employee = AnalyticsEmployee(
            id = employee.id,
            name = employee.name,
            lastName = employee.lastName,
            label = employee.label,
            position = position,
        ),
        current = current,
        previous = totals(scope, currency, previous),
        revenueShare = if (totalEarned.value > 0) {
            current.earned.value.toDouble() / totalEarned.value
        } else {
            0.0
        },
    )
}
