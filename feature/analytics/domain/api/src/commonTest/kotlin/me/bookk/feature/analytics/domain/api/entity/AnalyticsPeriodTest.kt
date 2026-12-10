package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnalyticsPeriodTest {

    @Test
    fun `week ends six days after its start`() = runUnitTest {
        given()
        val week = AnalyticsPeriod.Week(LocalDate(2026, 12, 7))

        whenn()
        val end = week.end

        then()
        assertEquals(LocalDate(2026, 12, 13), end)
    }

    @Test
    fun `previous week starts seven days earlier`() = runUnitTest {
        given()
        val week = AnalyticsPeriod.Week(LocalDate(2026, 12, 7))

        whenn()
        val previous = week.previous()

        then()
        assertEquals(AnalyticsPeriod.Week(LocalDate(2026, 11, 30)), previous)
    }

    @Test
    fun `previous week crosses the year boundary`() = runUnitTest {
        given()
        val week = AnalyticsPeriod.Week(LocalDate(2027, 1, 4))

        whenn()
        val previous = week.previous()

        then()
        assertEquals(AnalyticsPeriod.Week(LocalDate(2026, 12, 28)), previous)
    }

    @Test
    fun `next week starts seven days later`() = runUnitTest {
        given()
        val week = AnalyticsPeriod.Week(LocalDate(2026, 12, 28))

        whenn()
        val next = week.next()

        then()
        assertEquals(AnalyticsPeriod.Week(LocalDate(2027, 1, 4)), next)
    }

    @Test
    fun `month spans its first to its last day`() = runUnitTest {
        given()
        val month = AnalyticsPeriod.Month(2026, Month.NOVEMBER)

        whenn()
        val range = month.start..month.end

        then()
        assertEquals(LocalDate(2026, 11, 1)..LocalDate(2026, 11, 30), range)
    }

    @Test
    fun `february of a leap year ends on the 29th`() = runUnitTest {
        given()
        val month = AnalyticsPeriod.Month(2028, Month.FEBRUARY)

        whenn()
        val end = month.end

        then()
        assertEquals(LocalDate(2028, 2, 29), end)
    }

    @Test
    fun `february of a common year ends on the 28th`() = runUnitTest {
        given()
        val month = AnalyticsPeriod.Month(2027, Month.FEBRUARY)

        whenn()
        val end = month.end

        then()
        assertEquals(LocalDate(2027, 2, 28), end)
    }

    @Test
    fun `previous month of january is december of the year before`() = runUnitTest {
        given()
        val month = AnalyticsPeriod.Month(2027, Month.JANUARY)

        whenn()
        val previous = month.previous()

        then()
        assertEquals(AnalyticsPeriod.Month(2026, Month.DECEMBER), previous)
    }

    @Test
    fun `previous month of march is february of the same year`() = runUnitTest {
        given()
        val month = AnalyticsPeriod.Month(2026, Month.MARCH)

        whenn()
        val previous = month.previous()

        then()
        assertEquals(AnalyticsPeriod.Month(2026, Month.FEBRUARY), previous)
    }

    @Test
    fun `next month of december is january of the year after`() = runUnitTest {
        given()
        val month = AnalyticsPeriod.Month(2026, Month.DECEMBER)

        whenn()
        val next = month.next()

        then()
        assertEquals(AnalyticsPeriod.Month(2027, Month.JANUARY), next)
    }

    @Test
    fun `month of a date is the month that holds it`() = runUnitTest {
        given()
        val date = LocalDate(2026, 12, 10)

        whenn()
        val month = AnalyticsPeriod.Month.of(date)

        then()
        assertEquals(AnalyticsPeriod.Month(2026, Month.DECEMBER), month)
    }

    @Test
    fun `previous custom range is the same number of days right before it`() = runUnitTest {
        given()
        val custom = AnalyticsPeriod.Custom(LocalDate(2026, 11, 1), LocalDate(2026, 12, 15))

        whenn()
        val previous = custom.previous()

        then()
        assertEquals(
            AnalyticsPeriod.Custom(LocalDate(2026, 9, 17), LocalDate(2026, 10, 31)),
            previous,
        )
    }

    @Test
    fun `previous custom range crosses the year boundary`() = runUnitTest {
        given()
        val custom = AnalyticsPeriod.Custom(LocalDate(2027, 1, 1), LocalDate(2027, 1, 10))

        whenn()
        val previous = custom.previous()

        then()
        assertEquals(
            AnalyticsPeriod.Custom(LocalDate(2026, 12, 22), LocalDate(2026, 12, 31)),
            previous,
        )
    }

    @Test
    fun `previous single day range is the day before`() = runUnitTest {
        given()
        val custom = AnalyticsPeriod.Custom(LocalDate(2026, 3, 1), LocalDate(2026, 3, 1))

        whenn()
        val previous = custom.previous()

        then()
        assertEquals(
            AnalyticsPeriod.Custom(LocalDate(2026, 2, 28), LocalDate(2026, 2, 28)),
            previous,
        )
    }

    @Test
    fun `next custom range is the same number of days right after it`() = runUnitTest {
        given()
        val custom = AnalyticsPeriod.Custom(LocalDate(2026, 12, 20), LocalDate(2026, 12, 31))

        whenn()
        val next = custom.next()

        then()
        assertEquals(
            AnalyticsPeriod.Custom(LocalDate(2027, 1, 1), LocalDate(2027, 1, 12)),
            next,
        )
    }

    @Test
    fun `custom range that ends before it starts is rejected`() = runUnitTest {
        given()
        val start = LocalDate(2026, 12, 10)

        whenn()
        val failure = assertFailsWith<IllegalArgumentException> {
            AnalyticsPeriod.Custom(start, LocalDate(2026, 12, 9))
        }

        then()
        assertTrue(failure.message.orEmpty().isNotEmpty())
    }

    @Test
    fun `custom range lasts its number of days`() = runUnitTest {
        given()
        val custom = AnalyticsPeriod.Custom(LocalDate(2026, 11, 1), LocalDate(2026, 12, 15))

        whenn()
        val days = custom.days

        then()
        assertEquals(45, days)
    }

    @Test
    fun `period holding today has no next period to show`() = runUnitTest {
        given()
        val selection = AnalyticsPeriodSelection(
            period = AnalyticsPeriod.Month(2026, Month.DECEMBER),
            today = LocalDate(2026, 12, 31),
        )

        whenn()
        val canGoForward = selection.canGoForward

        then()
        assertFalse(canGoForward)
    }

    @Test
    fun `period that ended before today has a next period to show`() = runUnitTest {
        given()
        val selection = AnalyticsPeriodSelection(
            period = AnalyticsPeriod.Month(2026, Month.NOVEMBER),
            today = LocalDate(2026, 12, 1),
        )

        whenn()
        val canGoForward = selection.canGoForward

        then()
        assertTrue(canGoForward)
    }
}
