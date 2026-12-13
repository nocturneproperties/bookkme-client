package me.bookk.feature.analytics.domain.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import kotlin.uuid.Uuid

interface AnalyticsDayDataSource {
    suspend fun fetchDays(businessId: Uuid, from: LocalDate, to: LocalDate): List<AnalyticsDay>
    fun observeDaysInDb(businessId: Uuid, from: LocalDate, to: LocalDate): Flow<List<AnalyticsDay>>
    fun observeSyncedDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsSyncedDay>>
    suspend fun getSyncedDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsSyncedDay>
    suspend fun replaceDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        days: List<AnalyticsDay>,
        syncedDays: List<AnalyticsSyncedDay>,
    )
}
