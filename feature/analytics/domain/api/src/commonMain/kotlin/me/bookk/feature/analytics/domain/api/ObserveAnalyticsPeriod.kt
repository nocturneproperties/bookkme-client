package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import kotlin.uuid.Uuid

interface ObserveAnalyticsPeriod {
    fun flow(businessId: Uuid): Flow<AnalyticsPeriodSelection>
}
