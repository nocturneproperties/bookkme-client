package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.toLocalDateTime
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class GetAnalyticsClientsImpl(
    private val getAnalyticsVisits: GetAnalyticsVisits,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val clock: Clock,
) : GetAnalyticsClients {

    override fun flow(
        businessId: Uuid,
        period: AnalyticsPeriod,
        scope: AnalyticsScope,
    ): Flow<AnalyticsClientReport> {
        return combine(
            getAnalyticsVisits.flow(businessId),
            getAppointmentSettings.businessTimeZone(businessId),
        ) { visits, timeZone ->
            val calculation = AnalyticsClientCalculation(
                visits = visits.visits.filter { it.isIn(scope) },
                scheduledClientIds = visits.scheduledClientIds,
                today = clock.now().toLocalDateTime(timeZone).date,
            )
            AnalyticsClientReport(visits.isSynced, calculation.figures(period))
        }
    }

    override suspend fun refresh(businessId: Uuid, force: Boolean) {
        runSuspendCatching { getAnalyticsVisits.refresh(businessId, force) }
            .onFailure {
                if (it is GetAnalyticsVisits.Error.AccessDenied) {
                    throw GetAnalyticsClients.Error.AccessDenied()
                }
            }
            .getOrThrow()
    }
}

private fun AnalyticsVisit.isIn(scope: AnalyticsScope): Boolean {
    return when (scope) {
        AnalyticsScope.Business -> true
        is AnalyticsScope.Employee -> employeeId == scope.id
    }
}
