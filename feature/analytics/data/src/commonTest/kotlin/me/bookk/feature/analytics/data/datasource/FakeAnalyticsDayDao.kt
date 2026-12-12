package me.bookk.feature.analytics.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.database.dao.AnalyticsDayDao
import me.bookk.database.entity.AnalyticsDayBucketEntity
import me.bookk.database.entity.AnalyticsDayEntity
import me.bookk.database.entity.AnalyticsDayServiceEntity
import me.bookk.database.entity.AnalyticsSyncedDayEntity
import me.bookk.database.relation.AnalyticsDayLocal
import kotlin.uuid.Uuid

internal class FakeAnalyticsDayDao : AnalyticsDayDao() {
    private val days = MutableStateFlow<List<AnalyticsDayEntity>>(emptyList())
    private val buckets = MutableStateFlow<List<AnalyticsDayBucketEntity>>(emptyList())
    private val services = MutableStateFlow<List<AnalyticsDayServiceEntity>>(emptyList())
    private val syncedDays = MutableStateFlow<List<AnalyticsSyncedDayEntity>>(emptyList())

    override fun observeDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsDayLocal>> {
        return combine(days, buckets, services) { days, buckets, services ->
            days.filter { it.businessId == businessId && it.day in from..to }
                .map { day ->
                    AnalyticsDayLocal(
                        entity = day,
                        buckets = buckets.filter { it.belongsTo(day) },
                        services = services.filter { it.belongsTo(day) },
                    )
                }
        }
    }

    override fun observeSyncedDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsSyncedDayEntity>> {
        return syncedDays.map { stored -> stored.filter { it.isIn(businessId, from, to) } }
    }

    override suspend fun getSyncedDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsSyncedDayEntity> {
        return syncedDays.value.filter { it.isIn(businessId, from, to) }
    }

    override suspend fun deleteDays(businessId: Uuid, from: LocalDate, to: LocalDate) {
        val removed = days.value.filter { it.businessId == businessId && it.day in from..to }
        days.value -= removed.toSet()
        buckets.value = buckets.value.filterNot { bucket -> removed.any { bucket.belongsTo(it) } }
        services.value =
            services.value.filterNot { service -> removed.any { service.belongsTo(it) } }
    }

    override suspend fun deleteSyncedDays(businessId: Uuid, from: LocalDate, to: LocalDate) {
        syncedDays.value = syncedDays.value.filterNot { it.isIn(businessId, from, to) }
    }

    override suspend fun insertDays(days: List<AnalyticsDayEntity>) {
        this.days.value += days
    }

    override suspend fun insertBuckets(buckets: List<AnalyticsDayBucketEntity>) {
        this.buckets.value += buckets
    }

    override suspend fun insertServices(services: List<AnalyticsDayServiceEntity>) {
        this.services.value += services
    }

    override suspend fun insertSyncedDays(syncedDays: List<AnalyticsSyncedDayEntity>) {
        this.syncedDays.value += syncedDays
    }

    override suspend fun clearDays() {
        days.value = emptyList()
        buckets.value = emptyList()
        services.value = emptyList()
    }

    override suspend fun clearSyncedDays() {
        syncedDays.value = emptyList()
    }

    private fun AnalyticsDayBucketEntity.belongsTo(day: AnalyticsDayEntity): Boolean {
        return businessId == day.businessId && employeeId == day.employeeId && this.day == day.day
    }

    private fun AnalyticsDayServiceEntity.belongsTo(day: AnalyticsDayEntity): Boolean {
        return businessId == day.businessId && employeeId == day.employeeId && this.day == day.day
    }

    private fun AnalyticsSyncedDayEntity.isIn(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Boolean {
        return this.businessId == businessId && day in from..to
    }
}
