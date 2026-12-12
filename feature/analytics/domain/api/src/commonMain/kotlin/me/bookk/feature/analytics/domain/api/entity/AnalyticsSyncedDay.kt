package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

data class AnalyticsSyncedDay(
    val day: LocalDate,
    val fetchedAt: Instant,
    val hasRequestData: Boolean,
) {

    fun needsFetch(now: Instant, force: Boolean, timeZone: TimeZone): Boolean {
        return !isFinal(timeZone) && (force || now - fetchedAt >= REFRESH_INTERVAL)
    }

    private fun isFinal(timeZone: TimeZone): Boolean {
        val fetchedOn = fetchedAt.toLocalDateTime(timeZone).date
        return day < fetchedOn.minus(DAYS_UNTIL_FINAL, DateTimeUnit.DAY)
    }

    companion object {
        private val REFRESH_INTERVAL = 10.minutes
        private const val DAYS_UNTIL_FINAL = 8
        private const val DAYS_WITH_REQUEST_DATA = 60

        fun fetched(
            day: LocalDate,
            rows: List<AnalyticsDay>,
            fetchedAt: Instant,
            today: LocalDate,
        ): AnalyticsSyncedDay {
            return AnalyticsSyncedDay(
                day = day,
                fetchedAt = fetchedAt,
                hasRequestData = hasRequestData(day, rows, today),
            )
        }

        private fun hasRequestData(
            day: LocalDate,
            rows: List<AnalyticsDay>,
            today: LocalDate,
        ): Boolean {
            if (rows.isNotEmpty()) {
                return rows.all { it.requests != null }
            }
            return day >= today.minus(DAYS_WITH_REQUEST_DATA, DateTimeUnit.DAY)
        }
    }
}
