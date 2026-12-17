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
    val maxBookingDaysAhead: Int = MAX_BOOKING_DAYS_AHEAD,
) {
    fun isClosedOn(date: LocalDate): Boolean {
        return date.dayOfWeek in closedWeekdays || daysOff.any { date in it }
    }

    fun lastBookableDay(today: LocalDate): LocalDate {
        return today.plus(maxBookingDaysAhead, DateTimeUnit.DAY)
    }

    companion object {
        const val MAX_BOOKING_DAYS_AHEAD = 730
    }
}
