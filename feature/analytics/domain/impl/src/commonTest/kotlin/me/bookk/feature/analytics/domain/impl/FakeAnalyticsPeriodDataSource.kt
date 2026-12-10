package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.datasource.AnalyticsPeriodDataSource
import kotlin.uuid.Uuid

internal class FakeAnalyticsPeriodDataSource : AnalyticsPeriodDataSource {

    private val periods = MutableStateFlow<Map<Uuid, AnalyticsPeriod>>(emptyMap())

    override fun observePeriod(businessId: Uuid): Flow<AnalyticsPeriod?> {
        return periods.map { it[businessId] }
    }

    override suspend fun savePeriod(businessId: Uuid, period: AnalyticsPeriod) {
        periods.update { it + (businessId to period) }
    }

    fun periodOf(businessId: Uuid): AnalyticsPeriod? {
        return periods.value[businessId]
    }
}
