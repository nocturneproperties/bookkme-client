package me.bookk.feature.analytics.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.AnalyticsVisitDao
import me.bookk.database.entity.AnalyticsScheduledClientEntity
import me.bookk.database.entity.AnalyticsVisitSyncEntity
import me.bookk.feature.analytics.data.mapping.toDomain
import me.bookk.feature.analytics.data.mapping.toEntity
import me.bookk.feature.analytics.data.remote.api.AnalyticsRouting
import me.bookk.feature.analytics.data.remote.model.AnalyticsVisitsRemote
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitSync
import me.bookk.feature.analytics.domain.datasource.AnalyticsVisitDataSource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class CommonAnalyticsVisitDataSource(
    private val httpClient: HttpClient,
    private val analyticsVisitDao: AnalyticsVisitDao,
) : DataSource(),
    AnalyticsVisitDataSource,
    LogOutAction {

    override suspend fun fetchVisits(businessId: Uuid, since: String?): AnalyticsVisitChanges =
        mapExceptions {
            val business = AnalyticsRouting.Api.Business(businessId = businessId)
            httpClient.get(AnalyticsRouting.Api.Business.Visits(business, since))
                .body<AnalyticsVisitsRemote>()
                .toDomain()
        }

    override fun observeVisitsInDb(businessId: Uuid): Flow<List<AnalyticsVisit>> {
        return analyticsVisitDao.observeVisits(businessId)
            .map { visits -> visits.map { it.toDomain() } }
            .mapErrors()
    }

    override fun observeScheduledClientIdsInDb(businessId: Uuid): Flow<Set<Uuid>> {
        return analyticsVisitDao.observeScheduledClientIds(businessId)
            .map { it.toSet() }
            .mapErrors()
    }

    override fun observeVisitSyncInDb(businessId: Uuid): Flow<AnalyticsVisitSync?> {
        return analyticsVisitDao.observeSync(businessId)
            .map { it?.toDomain() }
            .mapErrors()
    }

    override suspend fun getVisitSyncInDb(businessId: Uuid): AnalyticsVisitSync? = mapExceptions {
        analyticsVisitDao.getSync(businessId)?.toDomain()
    }

    override suspend fun saveVisitChangesInDb(
        businessId: Uuid,
        changes: AnalyticsVisitChanges,
        fetchedAt: Instant,
    ) = mapExceptions {
        analyticsVisitDao.replaceVisits(
            businessId = businessId,
            from = changes.replacesFrom,
            visits = changes.visits.map { it.toEntity(businessId) },
            scheduledClients = changes.scheduledClientIds.map {
                AnalyticsScheduledClientEntity(businessId, it)
            },
            sync = AnalyticsVisitSyncEntity(businessId, changes.syncToken, fetchedAt),
        )
    }

    override suspend fun doOnLogOut() {
        analyticsVisitDao.clear()
    }
}
