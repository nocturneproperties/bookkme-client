package me.bookk.feature.analytics.domain.impl

import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.datasource.AnalyticsPeriodDataSource
import kotlin.uuid.Uuid

internal class SelectAnalyticsPeriodImpl(
    private val dataSource: AnalyticsPeriodDataSource,
) : SelectAnalyticsPeriod {

    override suspend fun invoke(businessId: Uuid, period: AnalyticsPeriod) {
        dataSource.savePeriod(businessId, period)
    }
}
