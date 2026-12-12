package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import kotlin.uuid.Uuid

interface GetAnalyticsTeam {
    fun flow(businessId: Uuid, period: AnalyticsPeriod): Flow<AnalyticsTeamReport>
    suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
