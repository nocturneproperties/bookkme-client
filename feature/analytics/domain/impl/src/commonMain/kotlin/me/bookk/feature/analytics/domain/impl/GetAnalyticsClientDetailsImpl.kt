package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsNoShowClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTopClient
import kotlin.uuid.Uuid

internal class GetAnalyticsClientDetailsImpl(
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val getAnalyticsViewer: GetAnalyticsViewer,
    private val getAnalyticsReport: GetAnalyticsReport,
    private val getAnalyticsClients: GetAnalyticsClients,
    private val getAnalyticsClientCounts: GetAnalyticsClientCounts,
    private val getAnalyticsLostClients: GetAnalyticsLostClients,
    private val clientNames: AnalyticsClientNames,
) : GetAnalyticsClientDetails {

    override fun flow(businessId: Uuid, employeeId: Uuid?): Flow<AnalyticsClientDetails> {
        return combine(scopes(businessId, employeeId), periods(businessId), ::Pair)
            .flatMapLatest { (scope, period) ->
                details(AnalyticsClientsQuery(businessId, period, scope))
            }
    }

    override suspend fun refresh(
        businessId: Uuid,
        employeeId: Uuid?,
        period: AnalyticsPeriod,
        force: Boolean,
    ) {
        val query = AnalyticsClientsQuery(businessId, period, scope(businessId, employeeId))
        val failure = refreshEach(query, force).firstOrNull()
        failure?.let { throw it.toClientDetailsError() }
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

    private fun details(query: AnalyticsClientsQuery): Flow<AnalyticsClientDetails> {
        return combine(
            getAnalyticsReport.flow(query.businessId, query.period, query.scope),
            getAnalyticsClients.flow(query.businessId, query.period, query.scope),
            countsOfBothPeriods(query),
            getAnalyticsLostClients.flow(query),
            clientNames.flow(query.businessId),
        ) { report, clients, counts, lostClients, names ->
            ClientSources(report, clients, counts, lostClients, names).details()
        }
    }

    private fun countsOfBothPeriods(query: AnalyticsClientsQuery): Flow<PeriodCounts?> {
        if (query.scope !is AnalyticsScope.Business) return flowOf(null)

        return combine(
            getAnalyticsClientCounts.flow(query.businessId, query.period),
            getAnalyticsClientCounts.flow(query.businessId, query.period.previous()),
            ::PeriodCounts,
        )
    }

    private suspend fun refreshEach(
        query: AnalyticsClientsQuery,
        force: Boolean,
    ): List<Throwable> = coroutineScope {
        listOf(
            async { runSuspendCatching { refreshReport(query, force) } },
            async { runSuspendCatching { refreshVisitsAndNames(query, force) } },
            async { runSuspendCatching { refreshCounts(query, force) } },
        ).awaitAll().mapNotNull { it.exceptionOrNull() }
    }

    private suspend fun refreshReport(query: AnalyticsClientsQuery, force: Boolean) {
        getAnalyticsReport.refresh(query.businessId, query.period, force)
    }

    private suspend fun refreshVisitsAndNames(query: AnalyticsClientsQuery, force: Boolean) {
        getAnalyticsClients.refresh(query.businessId, force)
        getAnalyticsLostClients.refresh(query)
        clientNames.resolve(query.businessId, listedClientIds(query))
    }

    private suspend fun listedClientIds(query: AnalyticsClientsQuery): List<Uuid> {
        val figures = getAnalyticsClients.flow(query.businessId, query.period, query.scope)
            .first()
            .figures
        return figures.topClients.map { it.clientId } + figures.repeatedNoShows.map { it.clientId }
    }

    private suspend fun refreshCounts(query: AnalyticsClientsQuery, force: Boolean) {
        if (query.scope !is AnalyticsScope.Business) return

        coroutineScope {
            listOf(query.period, query.period.previous()).map { period ->
                async { getAnalyticsClientCounts.refresh(query.businessId, period, force) }
            }.awaitAll()
        }
    }

    private class PeriodCounts(
        val current: AnalyticsClientCounts?,
        val previous: AnalyticsClientCounts?,
    )

    private class ClientSources(
        val report: AnalyticsReport,
        val clients: AnalyticsClientReport,
        val counts: PeriodCounts?,
        val lostClients: List<AnalyticsLostClient>,
        val names: Map<Uuid, AnalyticsClientName>,
    ) {
        fun details(): AnalyticsClientDetails {
            val figures = clients.figures
            return AnalyticsClientDetails(
                isSynced = report.isSynced && clients.isSynced && areCountsFetched(),
                report = report,
                figures = figures,
                newClients = counts?.current?.newClients() ?: figures.current.firstVisits,
                previousNewClients = counts?.previous?.newClients()
                    ?: figures.previous.firstVisits,
                businessCounts = counts?.let { it.current ?: NO_COUNTS },
                lostClients = lostClients.take(LISTED_CLIENTS),
                topClients = topClients(figures),
                repeatedNoShows = repeatedNoShows(figures),
            )
        }

        private fun areCountsFetched(): Boolean {
            return counts == null || (counts.current != null && counts.previous != null)
        }

        private fun AnalyticsClientCounts.newClients(): Int {
            return newOnline + newByTeam
        }

        private fun topClients(figures: AnalyticsClientFigures): List<AnalyticsTopClient> {
            return figures.topClients
                .mapNotNull { client -> named(client.clientId) { client.copy(name = it) } }
                .take(LISTED_CLIENTS)
        }

        private fun repeatedNoShows(figures: AnalyticsClientFigures): List<AnalyticsNoShowClient> {
            return figures.repeatedNoShows
                .mapNotNull { client -> named(client.clientId) { client.copy(name = it) } }
                .take(LISTED_CLIENTS)
        }

        private fun <T> named(clientId: Uuid, withName: (String?) -> T): T? {
            return when (val name = names[clientId]) {
                AnalyticsClientName.Removed -> null
                is AnalyticsClientName.Named -> withName(name.fullName)
                null -> withName(null)
            }
        }
    }

    private companion object {
        const val LISTED_CLIENTS = 3
        val NO_COUNTS = AnalyticsClientCounts(
            newOnline = 0,
            newByTeam = 0,
            withAccount = 0,
            withoutAccount = 0,
        )
    }
}

private fun Throwable.toClientDetailsError(): Throwable {
    return when (this) {
        is GetAnalyticsReport.Error.AccessDenied,
        is GetAnalyticsClients.Error.AccessDenied,
        is GetAnalyticsClientCounts.Error.AccessDenied,
        -> GetAnalyticsClientDetails.Error.AccessDenied()

        else -> this
    }
}
