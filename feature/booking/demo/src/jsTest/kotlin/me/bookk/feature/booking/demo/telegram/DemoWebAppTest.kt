package me.bookk.feature.booking.demo.telegram

import library.telegram.TelegramFeature
import library.telegram.TelegramWebApp
import library.telegram.supports
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class DemoWebAppTest {

    private class Fixture {
        val sut = DemoWebApp()
        val asTelegram: TelegramWebApp = sut
    }

    @Test
    fun `offers its own back button to the screens`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val isSupported = fixture.asTelegram.supports(TelegramFeature.BACK_BUTTON)

        then()
        assertTrue(isSupported)
    }

    @Test
    fun `offers no popups`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val isSupported = fixture.asTelegram.supports(TelegramFeature.POPUP)

        then()
        assertFalse(isSupported)
    }

    @Test
    fun `hands the screens the buttons the demo draws`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val mainButton = fixture.asTelegram.mainButton
        val backButton = fixture.asTelegram.backButton

        then()
        assertSame(fixture.sut.mainButton, mainButton)
        assertSame(fixture.sut.backButton, backButton)
    }

    @Test
    fun `runs the back handler only while the back button is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        var presses = 0
        fixture.asTelegram.backButton.onClick { presses++ }
        fixture.sut.backButton.press()
        fixture.asTelegram.backButton.show()

        whenn()
        fixture.sut.backButton.press()

        then()
        assertEquals(1, presses)
    }
}
