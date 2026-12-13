package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient

interface GetAnalyticsLostClients {
    fun flow(query: AnalyticsClientsQuery): Flow<List<AnalyticsLostClient>>
    suspend fun refresh(query: AnalyticsClientsQuery)
}
