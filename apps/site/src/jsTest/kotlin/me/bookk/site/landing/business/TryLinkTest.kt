package me.bookk.site.landing.business

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TryLinkTest {

    @Test
    fun `keeps a typed link name as it is`() = runUnitTest {
        given()
        val input = "studio-lina"

        whenn()
        val name = TryLink.typed(input)

        then()
        assertEquals("studio-lina", name)
    }

    @Test
    fun `lowercases a typed link name`() = runUnitTest {
        given()
        val input = "Studio-Lina"

        whenn()
        val name = TryLink.typed(input)

        then()
        assertEquals("studio-lina", name)
    }

    @Test
    fun `turns spaces and underscores into dashes`() = runUnitTest {
        given()
        val input = "studio lina_nails"

        whenn()
        val name = TryLink.typed(input)

        then()
        assertEquals("studio-lina-nails", name)
    }

    @Test
    fun `drops characters a link name cannot hold`() = runUnitTest {
        given()
        val input = "studio.lina!ʼ"

        whenn()
        val name = TryLink.typed(input)

        then()
        assertEquals("studiolina", name)
    }

    @Test
    fun `keeps the last path segment of a pasted address`() = runUnitTest {
        given()
        val input = "https://app.bookkme.com/studio-lina"

        whenn()
        val name = TryLink.typed(input)

        then()
        assertEquals("studio-lina", name)
    }

    @Test
    fun `stops at the longest link name`() = runUnitTest {
        given()
        val input = "a".repeat(40)

        whenn()
        val name = TryLink.typed(input)

        then()
        assertEquals("a".repeat(32), name)
    }

    @Test
    fun `opens a valid link name in the booking app`() = runUnitTest {
        given()
        val name = "studio-lina"

        whenn()
        val url = TryLink.url(name)

        then()
        assertEquals("https://app.bookkme.com/studio-lina", url)
    }

    @Test
    fun `opens nothing for an empty link name`() = runUnitTest {
        given()
        val name = ""

        whenn()
        val url = TryLink.url(name)

        then()
        assertNull(url)
    }

    @Test
    fun `opens nothing for a link name shorter than three characters`() = runUnitTest {
        given()
        val name = "ab"

        whenn()
        val url = TryLink.url(name)

        then()
        assertNull(url)
    }

    @Test
    fun `opens nothing for a link name ending in a dash`() = runUnitTest {
        given()
        val name = "studio-"

        whenn()
        val url = TryLink.url(name)

        then()
        assertNull(url)
    }

    @Test
    fun `shows the booking app address without its scheme`() = runUnitTest {
        given()
        val origin = "https://app.bookkme.com"

        whenn()
        val prefix = TryLink.prefix

        then()
        assertEquals(origin.removePrefix("https://") + "/", prefix)
    }
}
