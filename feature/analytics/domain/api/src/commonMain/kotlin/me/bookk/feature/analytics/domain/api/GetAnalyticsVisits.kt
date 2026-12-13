package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisits
import kotlin.uuid.Uuid

interface GetAnalyticsVisits {
    fun flow(businessId: Uuid): Flow<AnalyticsVisits>
    suspend fun refresh(businessId: Uuid, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
