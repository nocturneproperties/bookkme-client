package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.uuid.Uuid

interface GetAnalyticsClientDetails {
    fun flow(businessId: Uuid, employeeId: Uuid?): Flow<AnalyticsClientDetails>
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
