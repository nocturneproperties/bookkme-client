package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsOverview
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import kotlin.uuid.Uuid

internal class GetAnalyticsOverviewImpl(
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val getAnalyticsViewer: GetAnalyticsViewer,
    private val getAnalyticsReport: GetAnalyticsReport,
    private val getAnalyticsTeam: GetAnalyticsTeam,
    private val getAnalyticsClients: GetAnalyticsClients,
    private val getAnalyticsClientCounts: GetAnalyticsClientCounts,
) : GetAnalyticsOverview {

    override fun flow(businessId: Uuid): Flow<AnalyticsOverview> {
        return combine(viewer(businessId), periods(businessId), ::Pair)
            .flatMapLatest { (viewer, period) -> overview(businessId, period, viewer) }
    }

    override suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean) {
        val viewer = getAnalyticsViewer(businessId)
        val failure = refreshEach(businessId, period, viewer, force).firstOrNull()
        failure?.let { throw it.toOverviewError() }
    }

    private fun viewer(businessId: Uuid): Flow<AnalyticsViewer> = flow {
        emit(getAnalyticsViewer(businessId))
    }

    private fun periods(businessId: Uuid): Flow<AnalyticsPeriod> {
        return observeAnalyticsPeriod.flow(businessId)
            .map { it.period }
            .distinctUntilChanged()
    }

    private fun overview(
        businessId: Uuid,
        period: AnalyticsPeriod,
        viewer: AnalyticsViewer,
    ): Flow<AnalyticsOverview> {
        return combine(
            getAnalyticsReport.flow(businessId, period, viewer.scope),
            team(businessId, period, viewer),
            getAnalyticsClients.flow(businessId, period, viewer.scope),
            clientCounts(businessId, period, viewer),
        ) { report, team, clients, counts ->
            AnalyticsOverview(report, team, clientsOverview(clients, counts, viewer))
        }
    }

    private fun team(
        businessId: Uuid,
        period: AnalyticsPeriod,
        viewer: AnalyticsViewer,
    ): Flow<AnalyticsTeamReport?> {
        if (!viewer.isOwner) return flowOf(null)

        return getAnalyticsTeam.flow(businessId, period)
    }

    private fun clientCounts(
        businessId: Uuid,
        period: AnalyticsPeriod,
        viewer: AnalyticsViewer,
    ): Flow<AnalyticsClientCounts?> {
        if (!viewer.isOwner) return flowOf(null)

        return getAnalyticsClientCounts.flow(businessId, period)
    }

    private fun clientsOverview(
        clients: AnalyticsClientReport,
        counts: AnalyticsClientCounts?,
        viewer: AnalyticsViewer,
    ): AnalyticsClientsOverview {
        val newClients = if (viewer.isOwner) {
            counts?.let { it.newOnline + it.newByTeam }
        } else {
            clients.figures.current.firstVisits
        }
        return AnalyticsClientsOverview(
            isSynced = clients.isSynced && newClients != null,
            figures = clients.figures,
            newClients = newClients ?: 0,
        )
    }

    private suspend fun refreshEach(
        businessId: Uuid,
        period: AnalyticsPeriod,
        viewer: AnalyticsViewer,
        force: Boolean,
    ): List<Throwable> = coroutineScope {
        listOfNotNull(
            async { runSuspendCatching { getAnalyticsReport.refresh(businessId, period, force) } },
            async { runSuspendCatching { getAnalyticsClients.refresh(businessId, force) } },
            if (viewer.isOwner) {
                async {
                    runSuspendCatching {
                        getAnalyticsClientCounts.refresh(businessId, period, force)
                    }
                }
            } else {
                null
            },
        ).awaitAll().mapNotNull { it.exceptionOrNull() }
    }
}

private fun Throwable.toOverviewError(): Throwable {
    return when (this) {
        is GetAnalyticsReport.Error.AccessDenied,
        is GetAnalyticsClients.Error.AccessDenied,
        is GetAnalyticsClientCounts.Error.AccessDenied,
        -> GetAnalyticsOverview.Error.AccessDenied()

        else -> this
    }
}
