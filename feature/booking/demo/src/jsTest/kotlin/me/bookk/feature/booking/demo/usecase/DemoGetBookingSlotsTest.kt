package me.bookk.feature.booking.demo.usecase

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.booking.demo.FixedClock
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class DemoGetBookingSlotsTest {

    private class Fixture(
        now: String = "2026-12-07T06:00:00Z",
    ) {
        val timetable = BookingTimetable(
            businessName = "Studio Lina",
            timeZone = TimeZone.UTC,
            specialist = null,
            closedWeekdays = setOf(DayOfWeek.SUNDAY),
        )
        val sut = DemoGetBookingSlots(FixedClock(Instant.parse(now)))
    }

    @Test
    fun `returns a day for every date of the range`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val days = fixture.sut(
            Uuid.random(),
            fixture.timetable,
            LocalDate(2026, 12, 7),
            LocalDate(2026, 12, 13),
        )

        then()
        assertEquals(
            (7..13).map { LocalDate(2026, 12, it) },
            days.map { it.date },
        )
    }

    @Test
    fun `leaves a closed day without free times`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sunday = LocalDate(2026, 12, 13)

        whenn()
        val day = fixture.sut(Uuid.random(), fixture.timetable, sunday, sunday).single()

        then()
        assertTrue(day.isBusinessClosed)
        assertTrue(day.slots.isEmpty())
    }

    @Test
    fun `offers free times on an open day`() = runUnitTest {
        given()
        val fixture = Fixture()
        val tuesday = LocalDate(2026, 12, 8)

        whenn()
        val day = fixture.sut(Uuid.random(), fixture.timetable, tuesday, tuesday).single()

        then()
        assertEquals(
            Instant.parse("2026-12-08T09:00:00Z"),
            day.slots.first().start,
        )
        assertEquals(LocalTime(9, 0), day.slots.first().time)
    }

    @Test
    fun `leaves out the times that have already passed`() = runUnitTest {
        given()
        val fixture = Fixture(now = "2026-12-08T13:30:00Z")
        val today = LocalDate(2026, 12, 8)

        whenn()
        val day = fixture.sut(Uuid.random(), fixture.timetable, today, today).single()

        then()
        assertTrue(day.slots.isNotEmpty())
        assertTrue(day.slots.all { it.time > LocalTime(13, 30) })
    }

    @Test
    fun `offers at most two free times in each part of the day`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val days = fixture.sut(
            Uuid.random(),
            fixture.timetable,
            LocalDate(2026, 12, 7),
            LocalDate(2026, 12, 12),
        )

        then()
        days.forEach { day ->
            val counts = day.slots.groupingBy { it.time.partOfDay() }.eachCount()
            assertTrue(counts.values.all { it <= 2 }, "${day.date}: $counts")
        }
    }

    @Test
    fun `offers a free time in every part of an open day`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val days = fixture.sut(
            Uuid.random(),
            fixture.timetable,
            LocalDate(2026, 12, 7),
            LocalDate(2026, 12, 12),
        )

        then()
        days.forEach { day ->
            assertEquals(3, day.slots.map { it.time.partOfDay() }.toSet().size, "${day.date}")
        }
    }

    private fun LocalTime.partOfDay(): Int {
        return when {
            this < LocalTime(12, 0) -> 0
            this < LocalTime(17, 0) -> 1
            else -> 2
        }
    }
}
