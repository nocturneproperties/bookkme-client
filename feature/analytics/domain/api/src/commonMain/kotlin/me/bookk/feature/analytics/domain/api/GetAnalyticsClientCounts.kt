package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.uuid.Uuid

interface GetAnalyticsClientCounts {
    fun flow(businessId: Uuid, period: AnalyticsPeriod): Flow<AnalyticsClientCounts?>
    suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
