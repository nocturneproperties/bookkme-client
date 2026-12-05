package me.bookk.site.guides

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GuideChapterTest {

    @Test
    fun `contains a guide listed in it`() = runUnitTest {
        given()
        val guide = stubGuide("cancel")
        val chapter = stubChapter(stubGuide("create"), guide)

        whenn()
        val contains = chapter.contains(guide)

        then()
        assertTrue(contains)
    }

    @Test
    fun `does not contain a guide of another chapter`() = runUnitTest {
        given()
        val chapter = stubChapter(stubGuide("create"))

        whenn()
        val contains = chapter.contains(stubGuide("add-a-client"))

        then()
        assertFalse(contains)
    }

    @Test
    fun `contains nothing when no guide is open`() = runUnitTest {
        given()
        val chapter = stubChapter(stubGuide("create"))

        whenn()
        val contains = chapter.contains(null)

        then()
        assertFalse(contains)
    }
}
