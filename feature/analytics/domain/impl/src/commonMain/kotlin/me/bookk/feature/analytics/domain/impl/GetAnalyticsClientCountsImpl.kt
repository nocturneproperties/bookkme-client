package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientCountsDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsErrorCodes
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class GetAnalyticsClientCountsImpl(
    private val dataSource: AnalyticsClientCountsDataSource,
    private val clock: Clock,
) : GetAnalyticsClientCounts {

    override fun flow(businessId: Uuid, period: AnalyticsPeriod): Flow<AnalyticsClientCounts?> {
        return dataSource.observeClientCountsInDb(businessId, period.start, period.end)
    }

    override suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean) {
        val now = clock.now()
        if (!force && isFresh(businessId, period, now)) return

        val counts = fetch(businessId, period)
        dataSource.saveClientCountsInDb(businessId, period.start, period.end, counts, now)
    }

    private suspend fun isFresh(businessId: Uuid, period: AnalyticsPeriod, now: Instant): Boolean {
        val fetchedAt = dataSource.getClientCountsFetchedAtInDb(
            businessId,
            period.start,
            period.end,
        )
        return fetchedAt != null && now - fetchedAt < REFRESH_INTERVAL
    }

    private suspend fun fetch(businessId: Uuid, period: AnalyticsPeriod): AnalyticsClientCounts {
        return runSuspendCatching {
            dataSource.fetchClientCounts(businessId, period.start, period.end)
        }
            .onBusinessError {
                if (it.errorCode == AnalyticsErrorCodes.BUSINESS_ANALYTICS_ACCESS_DENIED) {
                    throw GetAnalyticsClientCounts.Error.AccessDenied()
                }
            }
            .getOrThrow()
    }

    private companion object {
        val REFRESH_INTERVAL = 10.minutes
    }
}
