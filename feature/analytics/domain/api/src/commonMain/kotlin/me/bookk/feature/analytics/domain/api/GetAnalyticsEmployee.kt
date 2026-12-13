package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployeeOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.uuid.Uuid

interface GetAnalyticsEmployee {
    fun flow(businessId: Uuid, employeeId: Uuid): Flow<AnalyticsEmployeeOverview>
    suspend fun refresh(businessId: Uuid, period: AnalyticsPeriod, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
