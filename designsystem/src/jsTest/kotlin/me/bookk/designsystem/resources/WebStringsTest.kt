package me.bookk.designsystem.resources

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class WebStringsTest {

    private class Fixture {
        val sut = WebStrings(
            fallback = """{"title":"Title","subtitle":"Subtitle"}""",
            languages = mapOf("uk" to """{"title":"Заголовок"}"""),
        ).provider()
    }

    @Test
    fun `resolves a string in the requested language`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val text = fixture.sut.provideString("title", "uk")

        then()
        assertEquals("Заголовок", text)
    }

    @Test
    fun `falls back to English for a string the language lacks`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val text = fixture.sut.provideString("subtitle", "uk")

        then()
        assertEquals("Subtitle", text)
    }

    @Test
    fun `uses English for a language without its own strings`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val text = fixture.sut.provideString("title", "en")

        then()
        assertEquals("Title", text)
    }

    @Test
    fun `fails for a string that does not exist`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val failure = runCatching { fixture.sut.provideString("missing", "uk") }

        then()
        assertFails { failure.getOrThrow() }
    }
}
