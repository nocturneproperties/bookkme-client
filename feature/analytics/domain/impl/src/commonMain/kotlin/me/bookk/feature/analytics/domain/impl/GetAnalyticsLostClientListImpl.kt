package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClientList
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import kotlin.uuid.Uuid

internal class GetAnalyticsLostClientListImpl(
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val getAnalyticsViewer: GetAnalyticsViewer,
    private val getAnalyticsClients: GetAnalyticsClients,
    private val getAnalyticsLostClients: GetAnalyticsLostClients,
) : GetAnalyticsLostClientList {

    override fun flow(businessId: Uuid, employeeId: Uuid?): Flow<List<AnalyticsLostClient>> {
        return combine(scopes(businessId, employeeId), periods(businessId), ::Pair)
            .flatMapLatest { (scope, period) ->
                getAnalyticsLostClients.flow(AnalyticsClientsQuery(businessId, period, scope))
            }
    }

    override suspend fun refresh(
        businessId: Uuid,
        employeeId: Uuid?,
        period: AnalyticsPeriod,
        force: Boolean,
    ) {
        val query = AnalyticsClientsQuery(businessId, period, scope(businessId, employeeId))
        syncVisits(businessId, force)
        getAnalyticsLostClients.refresh(query)
    }

    private fun scopes(businessId: Uuid, employeeId: Uuid?): Flow<AnalyticsScope> = flow {
        emit(scope(businessId, employeeId))
    }

    private suspend fun scope(businessId: Uuid, employeeId: Uuid?): AnalyticsScope {
        if (employeeId != null) return AnalyticsScope.Employee(employeeId)

        return getAnalyticsViewer(businessId).scope
    }

    private fun periods(businessId: Uuid): Flow<AnalyticsPeriod> {
        return observeAnalyticsPeriod.flow(businessId)
            .map { it.period }
            .distinctUntilChanged()
    }

    private suspend fun syncVisits(businessId: Uuid, force: Boolean) {
        runSuspendCatching { getAnalyticsClients.refresh(businessId, force) }
            .onFailure {
                if (it is GetAnalyticsClients.Error.AccessDenied) {
                    throw GetAnalyticsLostClientList.Error.AccessDenied()
                }
            }
            .getOrThrow()
    }
}
