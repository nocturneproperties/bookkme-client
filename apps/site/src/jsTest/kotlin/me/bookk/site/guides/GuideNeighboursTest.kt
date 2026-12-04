package me.bookk.site.guides

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GuideNeighboursTest {

    @Test
    fun `gives the first guide no previous guide`() = runUnitTest {
        given()
        val first = stubGuide("first")
        val chapters = listOf(stubChapter(first, stubGuide("second")))

        whenn()
        val neighbours = GuideNeighbours.of(chapters, first)

        then()
        assertNull(neighbours.previous)
        assertEquals("second", neighbours.next?.slug)
    }

    @Test
    fun `gives the last guide no next guide`() = runUnitTest {
        given()
        val last = stubGuide("last")
        val chapters = listOf(stubChapter(stubGuide("first"), last))

        whenn()
        val neighbours = GuideNeighbours.of(chapters, last)

        then()
        assertEquals("first", neighbours.previous?.slug)
        assertNull(neighbours.next)
    }

    @Test
    fun `continues into the next chapter after the last guide of a chapter`() = runUnitTest {
        given()
        val end = stubGuide("end")
        val chapters = listOf(
            stubChapter(stubGuide("start"), end),
            stubChapter(stubGuide("next"), stubGuide("after")),
        )

        whenn()
        val neighbours = GuideNeighbours.of(chapters, end)

        then()
        assertEquals("start", neighbours.previous?.slug)
        assertEquals("next", neighbours.next?.slug)
    }

    @Test
    fun `gives a guide alone in its list no neighbours`() = runUnitTest {
        given()
        val only = stubGuide("only")
        val chapters = listOf(stubChapter(only))

        whenn()
        val neighbours = GuideNeighbours.of(chapters, only)

        then()
        assertNull(neighbours.previous)
        assertNull(neighbours.next)
    }
}
