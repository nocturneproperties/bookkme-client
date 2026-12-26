package me.bookk.designsystem.resources

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AppLanguageTest {

    @Test
    fun `prefers the saved language`() = runUnitTest {
        given()
        val preferred = listOf("pl-PL")

        whenn()
        val language = AppLanguage.resolve("uk", preferred, AppLanguage.siteLanguages)

        then()
        assertEquals(AppLanguage.UK, language)
    }

    @Test
    fun `ignores a saved language that is not supported`() = runUnitTest {
        given()
        val preferred = listOf("uk")

        whenn()
        val language = AppLanguage.resolve("de", preferred, AppLanguage.siteLanguages)

        then()
        assertEquals(AppLanguage.UK, language)
    }

    @Test
    fun `does not offer russian on the site`() = runUnitTest {
        given()
        val preferred = listOf("ru-RU", "pl")

        whenn()
        val language = AppLanguage.resolve("ru", preferred, AppLanguage.siteLanguages)

        then()
        assertEquals(AppLanguage.PL, language)
    }

    @Test
    fun `offers russian when every app language is supported`() = runUnitTest {
        given()
        val preferred = listOf("ru-RU", "pl")

        whenn()
        val language = AppLanguage.resolve(null, preferred, AppLanguage.entries)

        then()
        assertEquals(AppLanguage.RU, language)
    }

    @Test
    fun `matches the first supported browser language by its primary subtag`() = runUnitTest {
        given()
        val preferred = listOf("de-DE", "pl-PL", "en-US")

        whenn()
        val language = AppLanguage.resolve(null, preferred, AppLanguage.siteLanguages)

        then()
        assertEquals(AppLanguage.PL, language)
    }

    @Test
    fun `falls back to english when no browser language is supported`() = runUnitTest {
        given()
        val preferred = listOf("de-DE", "fr")

        whenn()
        val language = AppLanguage.resolve(null, preferred, AppLanguage.siteLanguages)

        then()
        assertEquals(AppLanguage.EN, language)
    }
}
