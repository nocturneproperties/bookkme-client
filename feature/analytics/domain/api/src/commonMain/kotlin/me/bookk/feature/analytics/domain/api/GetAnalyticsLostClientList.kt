package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.uuid.Uuid

interface GetAnalyticsLostClientList {
    fun flow(businessId: Uuid, employeeId: Uuid?): Flow<List<AnalyticsLostClient>>
    suspend fun refresh(
        businessId: Uuid,
        employeeId: Uuid?,
        period: AnalyticsPeriod,
        force: Boolean,
    )

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
