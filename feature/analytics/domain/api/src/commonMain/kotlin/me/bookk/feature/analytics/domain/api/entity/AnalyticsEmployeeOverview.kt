package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsEmployeeOverview(
    val report: AnalyticsReport,
    val team: AnalyticsTeamReport,
    val clients: AnalyticsClientsOverview,
) {
    val isSynced: Boolean = report.isSynced && team.isSynced && clients.isSynced
}
