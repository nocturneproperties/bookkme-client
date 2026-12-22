package me.bookk.site.layout

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class PageLoadHoldTest {

    private class Fixture(
        isLoaded: Boolean = false,
    ) {
        val pending = mutableListOf<() -> Unit>()
        val sut = PageLoadHold(
            isLoaded = { isLoaded },
            delayLoad = { pending += it },
        )

        fun finishDelay() {
            pending.removeAt(0).invoke()
        }
    }

    @Test
    fun `delays the page load while held`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.hold()

        then()
        assertEquals(1, fixture.pending.size)
    }

    @Test
    fun `keeps delaying until released`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.hold()

        whenn()
        fixture.finishDelay()

        then()
        assertEquals(1, fixture.pending.size)
    }

    @Test
    fun `lets the page load after the last release`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.hold()
        fixture.sut.hold()
        fixture.sut.release()
        fixture.sut.release()

        whenn()
        fixture.finishDelay()

        then()
        assertEquals(0, fixture.pending.size)
    }

    @Test
    fun `keeps one delay for several holds`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.hold()
        fixture.sut.hold()

        then()
        assertEquals(1, fixture.pending.size)
    }

    @Test
    fun `does not delay a page that has already loaded`() = runUnitTest {
        given()
        val fixture = Fixture(isLoaded = true)

        whenn()
        fixture.sut.hold()

        then()
        assertEquals(0, fixture.pending.size)
    }
}
