package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class WorkingTimeTest {

    private val monday = LocalDate(2026, 12, 7)
    private val utc = TimeZone.UTC

    private fun schedule(
        vararg hours: Pair<String, String>,
        days: List<DayOfWeek> = DayOfWeek.entries,
        dayOffs: List<DayOffRange> = emptyList(),
    ): WorkingSchedule {
        val workingTime = hours.map {
            WorkHour(LocalTime.parse(it.first), LocalTime.parse(it.second))
        }
        return WorkingSchedule(
            days = DayOfWeek.entries.associateWith {
                DayOfWeekSchedule(it, workingTime, isActive = it in days)
            },
            dayOffs = dayOffs,
        )
    }

    @Test
    fun `counts the hours both the business and the employee work`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("09:00" to "18:00"), utc)

        whenn()
        val minutes = workingTime.minutes(schedule("12:00" to "20:00"), listOf(monday))

        then()
        assertEquals(6 * 60, minutes)
    }

    @Test
    fun `adds up every day of the range`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("09:00" to "17:00"), utc)
        val days = (0..6).map { LocalDate.fromEpochDays(monday.toEpochDays() + it) }

        whenn()
        val minutes = workingTime.minutes(
            schedule("09:00" to "17:00", days = listOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY)),
            days,
        )

        then()
        assertEquals(2 * 8 * 60, minutes)
    }

    @Test
    fun `counts nothing on a day the business is closed`() = runUnitTest {
        given()
        val workingTime = WorkingTime(
            schedule("09:00" to "17:00", days = listOf(DayOfWeek.TUESDAY)),
            utc,
        )

        whenn()
        val minutes = workingTime.minutes(schedule("09:00" to "17:00"), listOf(monday))

        then()
        assertEquals(0, minutes)
    }

    @Test
    fun `counts nothing on an employee day off`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("09:00" to "17:00"), utc)
        val employee = schedule("09:00" to "17:00", dayOffs = listOf(DayOffRange(monday, monday)))

        whenn()
        val minutes = workingTime.minutes(employee, listOf(monday))

        then()
        assertEquals(0, minutes)
    }

    @Test
    fun `counts a shift past midnight on the day it starts`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("18:00" to "03:00"), utc)

        whenn()
        val minutes = workingTime.minutes(schedule("20:00" to "02:00"), listOf(monday))

        then()
        assertEquals(6 * 60, minutes)
    }

    @Test
    fun `counts split hours once each`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("08:00" to "20:00"), utc)

        whenn()
        val minutes = workingTime.minutes(
            schedule("09:00" to "13:00", "14:00" to "18:00"),
            listOf(monday),
        )

        then()
        assertEquals(8 * 60, minutes)
    }

    @Test
    fun `counts the working time left after now`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("09:00" to "18:00"), utc)

        whenn()
        val minutes = workingTime.minutes(
            schedule("09:00" to "17:00"),
            listOf(monday),
            after = Instant.parse("2026-12-07T15:30:00Z"),
        )

        then()
        assertEquals(90, minutes)
    }

    @Test
    fun `counts the business time zone`() = runUnitTest {
        given()
        val kyiv = TimeZone.of("Europe/Kyiv")
        val workingTime = WorkingTime(schedule("09:00" to "18:00"), kyiv)

        whenn()
        val minutes = workingTime.minutes(
            schedule("09:00" to "18:00"),
            listOf(monday),
            after = Instant.parse("2026-12-07T14:00:00Z"),
        )

        then()
        assertEquals(120, minutes)
    }
}
