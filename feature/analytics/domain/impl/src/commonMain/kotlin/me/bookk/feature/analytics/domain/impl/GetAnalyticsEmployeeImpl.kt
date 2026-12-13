package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsEmployee
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployeeOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import kotlin.uuid.Uuid

internal class GetAnalyticsEmployeeImpl(
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val getAnalyticsReport: GetAnalyticsReport,
    private val getAnalyticsTeam: GetAnalyticsTeam,
    private val getAnalyticsClients: GetAnalyticsClients,
) : GetAnalyticsEmployee {

    override fun flow(businessId: Uuid, employeeId: Uuid): Flow<AnalyticsEmployeeOverview> {
        return periods(businessId)
            .flatMapLatest { overview(businessId, it, AnalyticsScope.Employee(employeeId)) }
    }

    override suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean) {
        val failure = refreshEach(businessId, period, force).firstOrNull()
        failure?.let { throw it.toEmployeeError() }
    }

    private fun periods(businessId: Uuid): Flow<AnalyticsPeriod> {
        return observeAnalyticsPeriod.flow(businessId)
            .map { it.period }
            .distinctUntilChanged()
    }

    private fun overview(
        businessId: Uuid,
        period: AnalyticsPeriod,
        scope: AnalyticsScope.Employee,
    ): Flow<AnalyticsEmployeeOverview> {
        return combine(
            getAnalyticsReport.flow(businessId, period, scope),
            getAnalyticsTeam.flow(businessId, period),
            getAnalyticsClients.flow(businessId, period, scope),
        ) { report, team, clients ->
            AnalyticsEmployeeOverview(report, team, clientsOverview(clients))
        }
    }

    private fun clientsOverview(clients: AnalyticsClientReport): AnalyticsClientsOverview {
        return AnalyticsClientsOverview(
            isSynced = clients.isSynced,
            figures = clients.figures,
            newClients = clients.figures.current.firstVisits,
        )
    }

    private suspend fun refreshEach(
        businessId: Uuid,
        period: AnalyticsPeriod,
        force: Boolean,
    ): List<Throwable> = coroutineScope {
        listOf(
            async { runSuspendCatching { getAnalyticsReport.refresh(businessId, period, force) } },
            async { runSuspendCatching { getAnalyticsClients.refresh(businessId, force) } },
        ).awaitAll().mapNotNull { it.exceptionOrNull() }
    }
}

private fun Throwable.toEmployeeError(): Throwable {
    return when (this) {
        is GetAnalyticsReport.Error.AccessDenied,
        is GetAnalyticsClients.Error.AccessDenied,
        -> GetAnalyticsEmployee.Error.AccessDenied()

        else -> this
    }
}
