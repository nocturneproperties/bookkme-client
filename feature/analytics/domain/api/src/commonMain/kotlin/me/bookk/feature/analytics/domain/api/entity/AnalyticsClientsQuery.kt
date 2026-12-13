package me.bookk.feature.analytics.domain.api.entity

import kotlin.uuid.Uuid

data class AnalyticsClientsQuery(
    val businessId: Uuid,
    val period: AnalyticsPeriod,
    val scope: AnalyticsScope,
)
