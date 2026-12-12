package me.bookk.feature.analytics.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import kotlin.uuid.Uuid

interface AnalyticsClientNameDataSource {
    suspend fun fetchClientNames(
        businessId: Uuid,
        clientIds: List<Uuid>,
    ): Map<Uuid, AnalyticsClientName.Named>
    fun observeClientNamesInDb(businessId: Uuid): Flow<Map<Uuid, AnalyticsClientName>>
    suspend fun saveClientNamesInDb(businessId: Uuid, names: Map<Uuid, AnalyticsClientName>)
}
