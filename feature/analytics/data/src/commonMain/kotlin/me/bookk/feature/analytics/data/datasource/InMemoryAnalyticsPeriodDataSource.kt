package me.bookk.feature.analytics.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.datasource.AnalyticsPeriodDataSource
import kotlin.uuid.Uuid

internal class InMemoryAnalyticsPeriodDataSource :
    AnalyticsPeriodDataSource,
    LogOutAction {

    private val periods = MutableStateFlow<Map<Uuid, AnalyticsPeriod>>(emptyMap())

    override fun observePeriod(businessId: Uuid): Flow<AnalyticsPeriod?> {
        return periods
            .map { it[businessId] }
            .distinctUntilChanged()
    }

    override suspend fun savePeriod(businessId: Uuid, period: AnalyticsPeriod) {
        periods.update { it + (businessId to period) }
    }

    override suspend fun doOnLogOut() {
        periods.value = emptyMap()
    }
}
