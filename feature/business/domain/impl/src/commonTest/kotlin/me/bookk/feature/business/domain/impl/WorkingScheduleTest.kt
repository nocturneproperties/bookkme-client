package me.bookk.feature.business.domain.impl

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkingScheduleTest {

    private val monday = LocalDate(2026, 12, 7)
    private val sunday = LocalDate(2026, 12, 13)
    private val nineToFive = WorkHour(LocalTime(9, 0), LocalTime(17, 0))
    private val tenToTwo = WorkHour(LocalTime(10, 0), LocalTime(14, 0))

    private fun weekdays(): Map<DayOfWeek, DayOfWeekSchedule> {
        return DayOfWeek.entries.associateWith {
            DayOfWeekSchedule(it, listOf(nineToFive), isActive = it != DayOfWeek.SUNDAY)
        }
    }

    private fun hours(from: Int, to: Int): WorkHour {
        return WorkHour(LocalTime(from, 0), LocalTime(to, 0))
    }

    @Test
    fun `works the weekday hours on an active weekday`() = runUnitTest {
        given()
        val schedule = stubWorkingSchedule(days = weekdays())

        whenn()
        val workingTime = schedule.workingTimeOn(monday)

        then()
        assertEquals(listOf(nineToFive), workingTime)
    }

    @Test
    fun `does not work on an inactive weekday`() = runUnitTest {
        given()
        val schedule = stubWorkingSchedule(days = weekdays())

        whenn()
        val workingTime = schedule.workingTimeOn(sunday)

        then()
        assertEquals(emptyList(), workingTime)
    }

    @Test
    fun `does not work on a weekday the schedule does not list`() = runUnitTest {
        given()
        val schedule = WorkingSchedule(days = emptyMap(), dayOffs = emptyList())

        whenn()
        val workingTime = schedule.workingTimeOn(monday)

        then()
        assertEquals(emptyList(), workingTime)
    }

    @Test
    fun `does not work on the first and the last day of a day off`() = runUnitTest {
        given()
        val schedule = stubWorkingSchedule(
            days = weekdays(),
            dayOffs = listOf(stubDayOff(start = monday, end = LocalDate(2026, 12, 8))),
        )

        whenn()
        val workingTime = listOf(monday, LocalDate(2026, 12, 8), LocalDate(2026, 12, 9))
            .map { schedule.workingTimeOn(it) }

        then()
        assertEquals(listOf(emptyList(), emptyList(), listOf(nineToFive)), workingTime)
    }

    @Test
    fun `works the hours of an extra working day on an inactive weekday`() = runUnitTest {
        given()
        val schedule = stubWorkingSchedule(
            days = weekdays(),
            extraWorkDays = listOf(stubExtraWorkDay(sunday, listOf(tenToTwo))),
        )

        whenn()
        val workingTime = schedule.workingTimeOn(sunday)

        then()
        assertEquals(listOf(tenToTwo), workingTime)
    }

    @Test
    fun `works the hours of an extra working day inside a day off`() = runUnitTest {
        given()
        val schedule = stubWorkingSchedule(
            days = weekdays(),
            dayOffs = listOf(stubDayOff(start = monday, end = sunday)),
            extraWorkDays = listOf(stubExtraWorkDay(monday, listOf(tenToTwo))),
        )

        whenn()
        val workingTime = schedule.workingTimeOn(monday)

        then()
        assertEquals(listOf(tenToTwo), workingTime)
    }

    @Test
    fun `an extra working day replaces the weekday hours`() = runUnitTest {
        given()
        val schedule = stubWorkingSchedule(
            days = weekdays(),
            extraWorkDays = listOf(stubExtraWorkDay(monday, listOf(tenToTwo))),
        )

        whenn()
        val workingTime = schedule.workingTimeOn(monday)

        then()
        assertEquals(listOf(tenToTwo), workingTime)
    }

    @Test
    fun `hours inside a longer range are within it`() = runUnitTest {
        given()
        val own = tenToTwo

        whenn()
        val isWithin = own.isWithin(listOf(nineToFive))

        then()
        assertTrue(isWithin)
    }

    @Test
    fun `the same hours are within the range`() = runUnitTest {
        given()
        val own = nineToFive

        whenn()
        val isWithin = own.isWithin(listOf(nineToFive))

        then()
        assertTrue(isWithin)
    }

    @Test
    fun `hours that start earlier or end later are not within the range`() = runUnitTest {
        given()
        val ranges = listOf(nineToFive)

        whenn()
        val isWithin = listOf(hours(8, 12), hours(12, 18)).map { it.isWithin(ranges) }

        then()
        assertEquals(listOf(false, false), isWithin)
    }

    @Test
    fun `hours are not within anything when there are no ranges`() = runUnitTest {
        given()
        val own = tenToTwo

        whenn()
        val isWithin = own.isWithin(emptyList())

        then()
        assertFalse(isWithin)
    }

    @Test
    fun `hours across two ranges that touch are within them`() = runUnitTest {
        given()
        val ranges = listOf(hours(13, 18), hours(9, 13))

        whenn()
        val isWithin = hours(10, 16).isWithin(ranges)

        then()
        assertTrue(isWithin)
    }

    @Test
    fun `hours across a break between two ranges are not within them`() = runUnitTest {
        given()
        val ranges = listOf(hours(9, 12), hours(13, 18))

        whenn()
        val isWithin = hours(10, 16).isWithin(ranges)

        then()
        assertFalse(isWithin)
    }

    @Test
    fun `hours past midnight are within a range that ends later the next day`() = runUnitTest {
        given()
        val ranges = listOf(hours(18, 3))

        whenn()
        val isWithin = listOf(hours(20, 2), hours(20, 4)).map { it.isWithin(ranges) }

        then()
        assertEquals(listOf(true, false), isWithin)
    }
}
