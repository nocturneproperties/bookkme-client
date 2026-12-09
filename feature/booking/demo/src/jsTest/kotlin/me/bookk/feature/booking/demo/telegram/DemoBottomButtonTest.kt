package me.bookk.feature.booking.demo.telegram

import library.telegram.TelegramBottomButtonParams
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DemoBottomButtonTest {

    private class Fixture {
        var presses = 0
        val onPressed: () -> Unit = { presses++ }
        val sut = DemoBottomButton()

        fun show(isActive: Boolean = true) {
            sut.setParams(params("Continue", isActive))
        }

        fun params(text: String, isActive: Boolean): TelegramBottomButtonParams {
            return js("({})").unsafeCast<TelegramBottomButtonParams>().also {
                it.text = text
                it.isActive = isActive
                it.isVisible = true
            }
        }
    }

    @Test
    fun `starts hidden`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val isVisible = fixture.sut.isVisible

        then()
        assertFalse(isVisible)
    }

    @Test
    fun `shows the text it is given`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.setParams(fixture.params("Send request", isActive = true))

        then()
        assertEquals("Send request", fixture.sut.text)
        assertTrue(fixture.sut.isVisible)
        assertTrue(fixture.sut.isActive)
    }

    @Test
    fun `runs its handler when pressed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.show()
        fixture.sut.onClick(fixture.onPressed)

        whenn()
        fixture.sut.press()

        then()
        assertEquals(1, fixture.presses)
    }

    @Test
    fun `ignores a press while inactive`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.show(isActive = false)
        fixture.sut.onClick(fixture.onPressed)

        whenn()
        fixture.sut.press()

        then()
        assertEquals(0, fixture.presses)
    }

    @Test
    fun `no longer runs a removed handler`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.show()
        fixture.sut.onClick(fixture.onPressed)
        fixture.sut.offClick(fixture.onPressed)

        whenn()
        fixture.sut.press()

        then()
        assertEquals(0, fixture.presses)
    }

    @Test
    fun `is inactive while it shows progress`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.show()

        whenn()
        fixture.sut.showProgress(leaveActive = false)

        then()
        assertTrue(fixture.sut.isProgressVisible)
        assertFalse(fixture.sut.isActive)
    }

    @Test
    fun `hides when asked to`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.show()

        whenn()
        fixture.sut.hide()

        then()
        assertFalse(fixture.sut.isVisible)
    }
}
