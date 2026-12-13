package me.bookk.feature.analytics.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.database.dao.AnalyticsClientCountsDao
import me.bookk.database.entity.AnalyticsClientCountsEntity
import kotlin.uuid.Uuid

internal class FakeAnalyticsClientCountsDao : AnalyticsClientCountsDao() {
    private val counts = MutableStateFlow<List<AnalyticsClientCountsEntity>>(emptyList())

    private fun List<AnalyticsClientCountsEntity>.find(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): AnalyticsClientCountsEntity? {
        return firstOrNull {
            it.businessId == businessId && it.periodStart == periodStart &&
                it.periodEnd == periodEnd
        }
    }

    override fun observeCounts(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): Flow<AnalyticsClientCountsEntity?> {
        return counts.map { it.find(businessId, periodStart, periodEnd) }
    }

    override suspend fun getCounts(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): AnalyticsClientCountsEntity? {
        return counts.value.find(businessId, periodStart, periodEnd)
    }

    override suspend fun deleteCounts(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ) {
        val stored = counts.value.find(businessId, periodStart, periodEnd)
        counts.value = counts.value.filterNot { it === stored }
    }

    override suspend fun insertCounts(counts: AnalyticsClientCountsEntity) {
        this.counts.value += counts
    }

    override suspend fun clear() {
        counts.value = emptyList()
    }
}
