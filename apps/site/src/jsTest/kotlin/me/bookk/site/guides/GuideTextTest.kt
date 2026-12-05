package me.bookk.site.guides

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class GuideTextTest {

    @Test
    fun `keeps text without marks as one plain span`() = runUnitTest {
        given()
        val text = "Pick the date, then the time."

        whenn()
        val spans = GuideText.spans(text)

        then()
        assertEquals(listOf(GuideTextSpan("Pick the date, then the time.", false)), spans)
    }

    @Test
    fun `marks the words between double asterisks as a control name`() = runUnitTest {
        given()
        val text = "Tap **Select client** and choose who it is for."

        whenn()
        val spans = GuideText.spans(text)

        then()
        assertEquals(
            listOf(
                GuideTextSpan("Tap ", false),
                GuideTextSpan("Select client", true),
                GuideTextSpan(" and choose who it is for.", false),
            ),
            spans,
        )
    }

    @Test
    fun `drops the empty spans around a control name at the edges`() = runUnitTest {
        given()
        val text = "**+**"

        whenn()
        val spans = GuideText.spans(text)

        then()
        assertEquals(listOf(GuideTextSpan("+", true)), spans)
    }
}
