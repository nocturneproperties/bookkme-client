package me.bookk.feature.analytics.domain.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import kotlin.time.Instant
import kotlin.uuid.Uuid

interface AnalyticsClientCountsDataSource {
    suspend fun fetchClientCounts(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): AnalyticsClientCounts
    fun observeClientCountsInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<AnalyticsClientCounts?>
    suspend fun getClientCountsFetchedAtInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Instant?
    suspend fun saveClientCountsInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        counts: AnalyticsClientCounts,
        fetchedAt: Instant,
    )
}
