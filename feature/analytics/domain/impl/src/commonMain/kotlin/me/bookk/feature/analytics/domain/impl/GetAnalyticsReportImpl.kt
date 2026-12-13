package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import library.money.api.Money
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.services.domain.api.service.GetBusinessServices
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class GetAnalyticsReportImpl(
    private val getAnalyticsDays: GetAnalyticsDays,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val getEmployees: GetEmployees,
    private val getBusinessServices: GetBusinessServices,
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val clock: Clock,
) : GetAnalyticsReport {

    override fun flow(
        businessId: Uuid,
        period: AnalyticsPeriod,
        scope: AnalyticsScope,
    ): Flow<AnalyticsReport> {
        return combine(
            getAnalyticsDays.flow(businessId, period.previous().start, period.end),
            getAppointmentSettings.flow(businessId),
            getEmployees.flow(),
            getBusinessServices.flow(businessId),
            observeUserBusinessesChanges.businessCurrency(businessId),
        ) { days, settings, employees, services, currency ->
            val snapshot = snapshot(businessId, period, days, settings, employees, currency)
            report(snapshot, scope, services)
        }
    }

    override suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean) {
        runSuspendCatching {
            getAnalyticsDays.refresh(businessId, period.previous().start, period.end, force)
        }
            .onFailure {
                if (it is GetAnalyticsDays.Error.AccessDenied) {
                    throw GetAnalyticsReport.Error.AccessDenied()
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

    private fun report(
        snapshot: AnalyticsSnapshot,
        scope: AnalyticsScope,
        services: List<Service>,
    ): AnalyticsReport {
        return AnalyticsReport(
            isSynced = snapshot.isSynced,
            figures = snapshot.figures(scope, services),
            isRefreshable = snapshot.isRefreshable,
        )
    }
}
