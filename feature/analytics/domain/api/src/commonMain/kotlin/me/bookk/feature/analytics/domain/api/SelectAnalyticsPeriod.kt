package me.bookk.feature.analytics.domain.api

import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import kotlin.uuid.Uuid

interface SelectAnalyticsPeriod {
    suspend operator fun invoke(businessId: Uuid, period: AnalyticsPeriod)
}
