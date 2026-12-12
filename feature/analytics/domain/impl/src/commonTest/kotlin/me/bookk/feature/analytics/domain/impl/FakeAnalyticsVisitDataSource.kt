package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitSync
import me.bookk.feature.analytics.domain.datasource.AnalyticsVisitDataSource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class FakeAnalyticsVisitDataSource : AnalyticsVisitDataSource {
    data class Fetch(
        val businessId: Uuid,
        val since: String?,
    )

    val fetches = mutableListOf<Fetch>()
    var remoteChanges: (since: String?) -> AnalyticsVisitChanges = {
        AnalyticsVisitChanges(null, "token", emptyList(), emptySet())
    }
    private val visits = MutableStateFlow<List<AnalyticsVisit>>(emptyList())
    private val scheduledClientIds = MutableStateFlow<Set<Uuid>>(emptySet())
    private val sync = MutableStateFlow<AnalyticsVisitSync?>(null)

    val storedVisits: List<AnalyticsVisit>
        get() {
            return visits.value
        }

    val storedSync: AnalyticsVisitSync?
        get() {
            return sync.value
        }

    fun store(
        visits: List<AnalyticsVisit>,
        sync: AnalyticsVisitSync?,
        scheduledClientIds: Set<Uuid> = emptySet(),
    ) {
        this.visits.value = visits
        this.sync.value = sync
        this.scheduledClientIds.value = scheduledClientIds
    }

    override suspend fun fetchVisits(businessId: Uuid, since: String?): AnalyticsVisitChanges {
        fetches += Fetch(businessId, since)
        return remoteChanges(since)
    }

    override fun observeVisitsInDb(businessId: Uuid): Flow<List<AnalyticsVisit>> {
        return visits
    }

    override fun observeScheduledClientIdsInDb(businessId: Uuid): Flow<Set<Uuid>> {
        return scheduledClientIds
    }

    override fun observeVisitSyncInDb(businessId: Uuid): Flow<AnalyticsVisitSync?> {
        return sync.map { it }
    }

    override suspend fun getVisitSyncInDb(businessId: Uuid): AnalyticsVisitSync? {
        return sync.value
    }

    override suspend fun saveVisitChangesInDb(
        businessId: Uuid,
        changes: AnalyticsVisitChanges,
        fetchedAt: Instant,
    ) {
        val kept = changes.replacesFrom?.let { from -> visits.value.filter { it.day < from } }
        visits.value = kept.orEmpty() + changes.visits
        scheduledClientIds.value = changes.scheduledClientIds
        sync.value = AnalyticsVisitSync(changes.syncToken, fetchedAt)
    }
}
