package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate
import library.money.api.Money
import kotlin.uuid.Uuid

data class AnalyticsClientReport(
    val isSynced: Boolean,
    val figures: AnalyticsClientFigures,
)

data class AnalyticsClientFigures(
    val period: AnalyticsPeriod,
    val current: AnalyticsClientTotals,
    val previous: AnalyticsClientTotals,
    val topClients: List<AnalyticsTopClient>,
    val repeatedNoShows: List<AnalyticsNoShowClient>,
)

data class AnalyticsClientTotals(
    val firstVisits: Int,
    val active: Int,
    val activeAtStart: Int,
    val lost: Int,
    val wonBack: Int,
    val completedVisits: Int,
    val returningVisits: Int,
    val returnsWithin60Days: Int,
    val medianDaysBetweenVisits: Int?,
    val withAccount: AnalyticsAccountGroup,
    val withoutAccount: AnalyticsAccountGroup,
) {
    val returningShare: Double?
        get() {
            return share(returningVisits, completedVisits)
        }

    val returnsWithin60DaysShare: Double?
        get() {
            return share(returnsWithin60Days, returningVisits)
        }

    val churnRate: Double?
        get() {
            return share(lost, activeAtStart)
        }
}

data class AnalyticsAccountGroup(
    val completed: Int,
    val noShows: Int,
    val clients: Int,
) {
    val noShowRate: Double?
        get() {
            return share(noShows, completed + noShows)
        }

    val visitsPerClient: Double?
        get() {
            return share(completed, clients)
        }
}

data class AnalyticsTopClient(
    val clientId: Uuid,
    val visits: Int,
    val revenue: Money,
    val hasAccount: Boolean,
    val name: String?,
)

data class AnalyticsNoShowClient(
    val clientId: Uuid,
    val noShows: Int,
    val lastNoShow: LocalDate,
    val name: String?,
)
