package me.bookk.feature.analytics.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.database.dao.AnalyticsVisitDao
import me.bookk.database.entity.AnalyticsScheduledClientEntity
import me.bookk.database.entity.AnalyticsVisitEntity
import me.bookk.database.entity.AnalyticsVisitSyncEntity
import kotlin.uuid.Uuid

internal class FakeAnalyticsVisitDao : AnalyticsVisitDao() {
    private val visits = MutableStateFlow<List<AnalyticsVisitEntity>>(emptyList())
    private val scheduledClients =
        MutableStateFlow<List<AnalyticsScheduledClientEntity>>(emptyList())
    private val syncs = MutableStateFlow<List<AnalyticsVisitSyncEntity>>(emptyList())

    override fun observeVisits(businessId: Uuid): Flow<List<AnalyticsVisitEntity>> {
        return visits.map { stored -> stored.filter { it.businessId == businessId } }
    }

    override fun observeScheduledClientIds(businessId: Uuid): Flow<List<Uuid>> {
        return scheduledClients.map { stored ->
            stored.filter { it.businessId == businessId }.map { it.clientId }
        }
    }

    override fun observeSync(businessId: Uuid): Flow<AnalyticsVisitSyncEntity?> {
        return syncs.map { stored -> stored.firstOrNull { it.businessId == businessId } }
    }

    override suspend fun getSync(businessId: Uuid): AnalyticsVisitSyncEntity? {
        return syncs.value.firstOrNull { it.businessId == businessId }
    }

    override suspend fun deleteVisits(businessId: Uuid) {
        visits.value = visits.value.filterNot { it.businessId == businessId }
    }

    override suspend fun deleteVisitsFrom(businessId: Uuid, from: LocalDate) {
        visits.value = visits.value.filterNot { it.businessId == businessId && it.day >= from }
    }

    override suspend fun deleteScheduledClients(businessId: Uuid) {
        scheduledClients.value = scheduledClients.value.filterNot { it.businessId == businessId }
    }

    override suspend fun deleteSync(businessId: Uuid) {
        syncs.value = syncs.value.filterNot { it.businessId == businessId }
    }

    override suspend fun insertVisits(visits: List<AnalyticsVisitEntity>) {
        this.visits.value += visits
    }

    override suspend fun insertScheduledClients(
        scheduledClients: List<AnalyticsScheduledClientEntity>,
    ) {
        this.scheduledClients.value += scheduledClients
    }

    override suspend fun insertSync(sync: AnalyticsVisitSyncEntity) {
        syncs.value += sync
    }

    override suspend fun clearVisits() {
        visits.value = emptyList()
    }

    override suspend fun clearScheduledClients() {
        scheduledClients.value = emptyList()
    }

    override suspend fun clearSyncs() {
        syncs.value = emptyList()
    }
}
