package me.bookk.feature.booking.demo.usecase

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import me.bookk.feature.booking.domain.api.GetBookingSlots
import me.bookk.feature.booking.domain.api.entity.BookingDay
import me.bookk.feature.booking.domain.api.entity.BookingSlot
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class DemoGetBookingSlots(
    private val clock: Clock,
) : GetBookingSlots {
    override suspend fun invoke(
        businessId: Uuid,
        timetable: BookingTimetable,
        from: LocalDate,
        to: LocalDate,
    ): List<BookingDay> {
        val now = clock.now()
        return datesBetween(from, to).map { day(it, timetable, now) }
    }

    private fun datesBetween(from: LocalDate, to: LocalDate): List<LocalDate> {
        return generateSequence(from) { it.plus(DatePeriod(days = 1)) }
            .takeWhile { it <= to }
            .toList()
    }

    private fun day(date: LocalDate, timetable: BookingTimetable, now: Instant): BookingDay {
        val isClosed = timetable.isClosedOn(date)
        val slots = if (isClosed) emptyList() else freeSlots(date, timetable, now)
        return BookingDay(date, slots, isBusinessClosed = isClosed)
    }

    private fun freeSlots(
        date: LocalDate,
        timetable: BookingTimetable,
        now: Instant,
    ): List<BookingSlot> {
        return OPENING_TIMES
            .filterIndexed { index, _ -> (date.day + index) % TAKEN_EVERY != 0 }
            .map { BookingSlot(date.atTime(it).toInstant(timetable.timeZone), it) }
            .filter { it.start > now }
    }

    private companion object {
        const val TAKEN_EVERY = 3
        val OPENING_TIMES = listOf(
            LocalTime(9, 0),
            LocalTime(9, 30),
            LocalTime(10, 30),
            LocalTime(11, 0),
            LocalTime(12, 30),
            LocalTime(13, 0),
            LocalTime(14, 30),
            LocalTime(15, 0),
            LocalTime(16, 30),
            LocalTime(17, 0),
            LocalTime(18, 0),
            LocalTime(18, 30),
        )
    }
}
