package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsDays(
    val days: List<AnalyticsDay>,
    val syncedDays: List<AnalyticsSyncedDay>,
)
