package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import kotlin.uuid.Uuid

interface GetAnalyticsClients {
    fun flow(
        businessId: Uuid,
        period: AnalyticsPeriod,
        scope: AnalyticsScope,
    ): Flow<AnalyticsClientReport>
    suspend fun refresh(businessId: Uuid, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
