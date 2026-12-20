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
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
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
        extraWorkDays: List<ExtraWorkDay> = emptyList(),
    ): WorkingSchedule {
        val workingTime = hours.map {
            WorkHour(LocalTime.parse(it.first), LocalTime.parse(it.second))
        }
        return WorkingSchedule(
            days = DayOfWeek.entries.associateWith {
                DayOfWeekSchedule(it, workingTime, isActive = it in days)
            },
            dayOffs = dayOffs,
            extraWorkDays = extraWorkDays,
        )
    }

    private fun extraWorkDay(date: LocalDate, from: String, to: String): ExtraWorkDay {
        return ExtraWorkDay(date, listOf(WorkHour(LocalTime.parse(from), LocalTime.parse(to))))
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
    fun `counts an extra working day on a weekday that is otherwise closed`() = runUnitTest {
        given()
        val tuesdays = listOf(DayOfWeek.TUESDAY)
        val workingTime = WorkingTime(
            schedule(
                "09:00" to "17:00",
                days = tuesdays,
                extraWorkDays = listOf(extraWorkDay(monday, "10:00", "16:00")),
            ),
            utc,
        )
        val employee = schedule(
            "09:00" to "17:00",
            days = tuesdays,
            extraWorkDays = listOf(extraWorkDay(monday, "12:00", "18:00")),
        )

        whenn()
        val minutes = workingTime.minutes(employee, listOf(monday))

        then()
        assertEquals(4 * 60, minutes)
    }

    @Test
    fun `uses the hours of an extra working day instead of the weekday hours`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("09:00" to "17:00"), utc)
        val employee = schedule(
            "09:00" to "17:00",
            extraWorkDays = listOf(extraWorkDay(monday, "09:00", "11:00")),
        )

        whenn()
        val minutes = workingTime.minutes(employee, listOf(monday))

        then()
        assertEquals(2 * 60, minutes)
    }

    @Test
    fun `counts an extra working day inside a day off`() = runUnitTest {
        given()
        val workingTime = WorkingTime(schedule("09:00" to "17:00"), utc)
        val employee = schedule(
            "09:00" to "17:00",
            dayOffs = listOf(DayOffRange(monday, monday)),
            extraWorkDays = listOf(extraWorkDay(monday, "10:00", "13:00")),
        )

        whenn()
        val minutes = workingTime.minutes(employee, listOf(monday))

        then()
        assertEquals(3 * 60, minutes)
    }

    @Test
    fun `counts nothing on an employee extra working day the business is closed on`() =
        runUnitTest {
            given()
            val workingTime = WorkingTime(
                schedule("09:00" to "17:00", days = listOf(DayOfWeek.TUESDAY)),
                utc,
            )
            val employee = schedule(
                "09:00" to "17:00",
                days = listOf(DayOfWeek.TUESDAY),
                extraWorkDays = listOf(extraWorkDay(monday, "10:00", "16:00")),
            )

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
