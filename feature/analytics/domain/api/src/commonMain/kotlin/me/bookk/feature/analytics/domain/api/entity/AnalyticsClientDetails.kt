package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsClientDetails(
    val isSynced: Boolean,
    val report: AnalyticsReport,
    val figures: AnalyticsClientFigures,
    val newClients: Int,
    val previousNewClients: Int,
    val businessCounts: AnalyticsClientCounts?,
    val lostClients: List<AnalyticsLostClient>,
    val topClients: List<AnalyticsTopClient>,
    val repeatedNoShows: List<AnalyticsNoShowClient>,
)
