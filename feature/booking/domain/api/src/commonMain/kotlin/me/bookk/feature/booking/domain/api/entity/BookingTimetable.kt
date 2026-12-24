package me.bookk.feature.booking.domain.api.entity

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus

data class BookingTimetable(
    val businessName: String,
    val timeZone: TimeZone,
    val specialist: BookingSpecialist?,
    val closedWeekdays: Set<DayOfWeek> = emptySet(),
    val daysOff: List<ClosedRange<LocalDate>> = emptyList(),
    val extraWorkDays: Set<LocalDate> = emptySet(),
    val maxBookingDaysAhead: Int = MAX_BOOKING_DAYS_AHEAD,
    val isDemo: Boolean = false,
) {
    fun isClosedOn(date: LocalDate): Boolean {
        if (date in extraWorkDays) return false

        return date.dayOfWeek in closedWeekdays || daysOff.any { date in it }
    }

    fun lastBookableDay(today: LocalDate): LocalDate {
        return today.plus(maxBookingDaysAhead, DateTimeUnit.DAY)
    }

    companion object {
        const val MAX_BOOKING_DAYS_AHEAD = 730
    }
}
