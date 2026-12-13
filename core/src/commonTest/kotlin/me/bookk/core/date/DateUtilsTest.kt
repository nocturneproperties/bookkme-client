package me.bookk.core.date

import kotlinx.datetime.LocalDate
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class DateUtilsTest {

    @Test
    fun `lists every day of a range with both ends`() = runUnitTest {
        given()
        val range = LocalDate(2026, 12, 1)..LocalDate(2026, 12, 3)

        whenn()
        val days = range.days()

        then()
        assertEquals(
            listOf(LocalDate(2026, 12, 1), LocalDate(2026, 12, 2), LocalDate(2026, 12, 3)),
            days,
        )
    }

    @Test
    fun `lists the single day of a one day range`() = runUnitTest {
        given()
        val range = LocalDate(2026, 12, 1)..LocalDate(2026, 12, 1)

        whenn()
        val days = range.days()

        then()
        assertEquals(listOf(LocalDate(2026, 12, 1)), days)
    }

    @Test
    fun `lists no days when the range ends before it starts`() = runUnitTest {
        given()
        val range = LocalDate(2026, 12, 3)..LocalDate(2026, 12, 1)

        whenn()
        val days = range.days()

        then()
        assertEquals(emptyList(), days)
    }

    @Test
    fun `continues across the end of a month and a year`() = runUnitTest {
        given()
        val range = LocalDate(2026, 12, 31)..LocalDate(2027, 1, 1)

        whenn()
        val days = range.days()

        then()
        assertEquals(listOf(LocalDate(2026, 12, 31), LocalDate(2027, 1, 1)), days)
    }
}
