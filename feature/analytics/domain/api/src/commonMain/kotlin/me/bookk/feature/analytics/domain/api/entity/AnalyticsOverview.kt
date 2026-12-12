package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsOverview(
    val report: AnalyticsReport,
    val team: AnalyticsTeamReport?,
    val clients: AnalyticsClientsOverview,
) {
    val isSynced: Boolean = report.isSynced && team?.isSynced != false && clients.isSynced
}

data class AnalyticsClientsOverview(
    val isSynced: Boolean,
    val figures: AnalyticsClientFigures,
    val newClients: Int,
)
