package me.bookk.feature.analytics.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.uuid.Uuid

interface AnalyticsPeriodDataSource {
    fun observePeriod(businessId: Uuid): Flow<AnalyticsPeriod?>
    suspend fun savePeriod(businessId: Uuid, period: AnalyticsPeriod)
}
