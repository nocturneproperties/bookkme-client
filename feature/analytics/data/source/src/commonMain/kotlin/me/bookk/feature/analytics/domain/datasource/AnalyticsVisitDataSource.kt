package me.bookk.feature.analytics.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitSync
import kotlin.time.Instant
import kotlin.uuid.Uuid

interface AnalyticsVisitDataSource {
    suspend fun fetchVisits(businessId: Uuid, since: String?): AnalyticsVisitChanges
    fun observeVisitsInDb(businessId: Uuid): Flow<List<AnalyticsVisit>>
    fun observeScheduledClientIdsInDb(businessId: Uuid): Flow<Set<Uuid>>
    fun observeVisitSyncInDb(businessId: Uuid): Flow<AnalyticsVisitSync?>
    suspend fun getVisitSyncInDb(businessId: Uuid): AnalyticsVisitSync?
    suspend fun saveVisitChangesInDb(
        businessId: Uuid,
        changes: AnalyticsVisitChanges,
        fetchedAt: Instant,
    )
}
