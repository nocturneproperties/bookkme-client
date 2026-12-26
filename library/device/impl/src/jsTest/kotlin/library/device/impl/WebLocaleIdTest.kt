package library.device.impl

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class WebLocaleIdTest {

    @Test
    fun `uses the language the app shows when the browser has another`() = runUnitTest {
        given()
        val shown = StringDesc.LocaleType.Custom("ru")

        whenn()
        val localeId = WebLocaleId.from(shown, browserLanguage = "en-US")

        then()
        assertEquals("ru", localeId)
    }

    @Test
    fun `uses the browser language when the app has not chosen one`() = runUnitTest {
        given()
        val shown = StringDesc.LocaleType.System

        whenn()
        val localeId = WebLocaleId.from(shown, browserLanguage = "pl-PL")

        then()
        assertEquals("pl-PL", localeId)
    }
}
