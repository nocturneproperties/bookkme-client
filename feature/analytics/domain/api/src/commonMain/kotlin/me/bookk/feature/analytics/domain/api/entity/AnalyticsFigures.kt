package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import library.money.api.Money
import kotlin.uuid.Uuid

data class AnalyticsFigures(
    val period: AnalyticsPeriod,
    val today: LocalDate,
    val current: AnalyticsTotals,
    val previous: AnalyticsTotals,
    val bookedAhead: AnalyticsBookedAhead?,
    val freeMinutesLeft: Int?,
    val requests: AnalyticsRequests?,
    val services: List<AnalyticsServiceFigure>,
    val servicesNotBooked: List<AnalyticsService>,
    val appointmentsByWeekday: Map<DayOfWeek, Int>,
    val completedByWeekdayHour: Map<DayOfWeek, Map<Int, Int>>,
) {
    val isFinished: Boolean
        get() {
            return period.end < today
        }

    val onTrackFor: Money?
        get() {
            return bookedAhead?.let { current.earned + it.value }
        }
}

data class AnalyticsBookedAhead(
    val value: Money,
    val appointments: Int,
)

data class AnalyticsRequests(
    val created: Int,
    val expired: Int?,
)

data class AnalyticsServiceFigure(
    val serviceId: Uuid,
    val name: String?,
    val completed: Int,
    val revenue: Money,
    val share: Double,
)

data class AnalyticsService(
    val id: Uuid,
    val name: String,
)
