package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate
import library.money.api.Money
import kotlin.uuid.Uuid

data class AnalyticsDay(
    val day: LocalDate,
    val employeeId: Uuid,
    val completed: Int,
    val cancelled: Int,
    val noShow: Int,
    val unresolved: Int,
    val scheduled: Int,
    val earned: Money,
    val lost: Money,
    val scheduledValue: Money,
    val upsellValue: Money,
    val upsellVisits: Int,
    val bookedMinutes: Int,
    val fromNow: AnalyticsFromNow?,
    val onlineCount: Int,
    val lastMinuteCancellations: Int,
    val leadTimeDays: List<AnalyticsBucket>,
    val completedByHour: List<AnalyticsBucket>,
    val services: List<AnalyticsServiceTotal>,
    val requests: AnalyticsRequestTotals?,
)

data class AnalyticsFromNow(
    val bookedMinutes: Int,
    val scheduledValue: Money,
    val scheduled: Int,
)

data class AnalyticsBucket(
    val start: Int,
    val count: Int,
)

data class AnalyticsServiceTotal(
    val serviceId: Uuid,
    val completed: Int,
    val revenue: Money,
)

data class AnalyticsRequestTotals(
    val created: Int,
    val expired: Int,
)
