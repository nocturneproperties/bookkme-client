package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsReport(
    val isSynced: Boolean,
    val figures: AnalyticsFigures?,
    val isRefreshable: Boolean,
)
