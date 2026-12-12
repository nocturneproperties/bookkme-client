package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import kotlin.uuid.Uuid

interface GetAnalyticsReport {
    fun flow(
        businessId: Uuid,
        period: AnalyticsPeriod,
        scope: AnalyticsScope,
    ): Flow<AnalyticsReport>
    suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
