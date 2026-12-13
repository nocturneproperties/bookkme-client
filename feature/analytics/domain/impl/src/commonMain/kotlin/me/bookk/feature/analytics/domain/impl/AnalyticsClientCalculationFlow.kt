package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.toLocalDateTime
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class SyncedClientCalculation(
    val isSynced: Boolean,
    val calculation: AnalyticsClientCalculation,
)

internal fun GetAnalyticsVisits.clientCalculation(
    businessId: Uuid,
    scope: AnalyticsScope,
    getAppointmentSettings: GetAppointmentSettings,
    clock: Clock,
): Flow<SyncedClientCalculation> {
    return combine(
        flow(businessId),
        getAppointmentSettings.businessTimeZone(businessId),
    ) { visits, timeZone ->
        val calculation = AnalyticsClientCalculation(
            visits = visits.visits.filter { it.isIn(scope) },
            scheduledClientIds = visits.scheduledClientIds,
            today = clock.now().toLocalDateTime(timeZone).date,
        )
        SyncedClientCalculation(visits.isSynced, calculation)
    }
}

private fun AnalyticsVisit.isIn(scope: AnalyticsScope): Boolean {
    return when (scope) {
        AnalyticsScope.Business -> true
        is AnalyticsScope.Employee -> employeeId == scope.id
    }
}
