package me.bookk.designsystem.uistate.schedule

import dev.icerock.moko.resources.format
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class DateRangePickerPresentationTest {

    private class Fixture {
        val formatter = object : DateLocalizer.Formatter {
            override fun format(date: LocalDateTime, relative: Boolean): String {
                return date.toString()
            }

            override fun format(date: LocalDate, relative: Boolean): String {
                return date.toString()
            }

            override fun format(time: LocalTime): String {
                return time.toString()
            }
        }
    }

    @Test
    fun `counts both the first and the last day of a range`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = DateRangePickerPresentation(
            LocalDate(2026, 12, 24),
            LocalDate(2026, 12, 26),
            fixture.formatter,
        )

        then()
        assertEquals(DesignSystem.plurals.schedule_day_off_length.format(3, 3), sut.length)
    }

    @Test
    fun `a single date is one day long`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = DateRangePickerPresentation(
            LocalDate(2027, 1, 1),
            LocalDate(2027, 1, 1),
            fixture.formatter,
        )

        then()
        assertEquals(DesignSystem.plurals.schedule_day_off_length.format(1, 1), sut.length)
    }

    @Test
    fun `counts the days across the end of a month`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = DateRangePickerPresentation(
            LocalDate(2027, 2, 27),
            LocalDate(2027, 3, 2),
            fixture.formatter,
        )

        then()
        assertEquals(DesignSystem.plurals.schedule_day_off_length.format(4, 4), sut.length)
    }
}
