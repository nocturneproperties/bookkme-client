package me.bookk.feature.booking.domain.api.entity

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

data class BookingTimetable(
    val businessName: String,
    val timeZone: TimeZone,
    val specialist: BookingSpecialist?,
    val closedWeekdays: Set<DayOfWeek> = emptySet(),
    val daysOff: List<ClosedRange<LocalDate>> = emptyList(),
    val extraWorkDays: Set<LocalDate> = emptySet(),
    val maxBookingDaysAhead: Int = MAX_BOOKING_DAYS_AHEAD,
    val minBookingNoticeMinutes: Int = 0,
    val isDemo: Boolean = false,
) {
    fun isClosedOn(date: LocalDate): Boolean {
        if (date in extraWorkDays) return false

        return date.dayOfWeek in closedWeekdays || daysOff.any { date in it }
    }

    fun lastBookableDay(today: LocalDate): LocalDate {
        return today.plus(maxBookingDaysAhead, DateTimeUnit.DAY)
    }

    fun isInsideNotice(date: LocalDate, now: Instant): Boolean {
        if (minBookingNoticeMinutes == 0) return false

        return date.atStartOfDayIn(timeZone) < now + minBookingNoticeMinutes.minutes
    }

    companion object {
        const val MAX_BOOKING_DAYS_AHEAD = 730
    }
}
