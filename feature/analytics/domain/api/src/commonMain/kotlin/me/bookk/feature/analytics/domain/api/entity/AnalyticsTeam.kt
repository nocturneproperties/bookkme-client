package me.bookk.feature.analytics.domain.api.entity

import kotlin.uuid.Uuid

data class AnalyticsTeamReport(
    val isSynced: Boolean,
    val team: AnalyticsTeam?,
)

data class AnalyticsTeam(
    val members: List<AnalyticsTeamMember>,
    val total: AnalyticsTotals,
    val previousTotal: AnalyticsTotals,
) {
    val averageCompleted: Double?
        get() {
            return if (members.isEmpty()) null else total.completed.toDouble() / members.size
        }
}

data class AnalyticsTeamMember(
    val employee: AnalyticsEmployee,
    val current: AnalyticsTotals,
    val previous: AnalyticsTotals,
    val revenueShare: Double,
)

data class AnalyticsEmployee(
    val id: Uuid,
    val name: String,
    val lastName: String,
    val label: String?,
    val position: Int,
)
