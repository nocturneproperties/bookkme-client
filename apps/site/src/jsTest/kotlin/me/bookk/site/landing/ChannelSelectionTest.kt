package me.bookk.site.landing

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class ChannelSelectionTest {

    @Test
    fun `lists Telegram first when Telegram leads`() = runUnitTest {
        given()
        val first = BookingChannel.TELEGRAM

        whenn()
        val channels = BookingChannel.startingWith(first)

        then()
        assertEquals(listOf(BookingChannel.TELEGRAM, BookingChannel.BROWSER), channels)
    }

    @Test
    fun `lists the browser first when the browser leads`() = runUnitTest {
        given()
        val first = BookingChannel.BROWSER

        whenn()
        val channels = BookingChannel.startingWith(first)

        then()
        assertEquals(listOf(BookingChannel.BROWSER, BookingChannel.TELEGRAM), channels)
    }

    @Test
    fun `opens on the first point of the leading channel`() = runUnitTest {
        given()
        val first = BookingChannel.BROWSER

        whenn()
        val selection = ChannelSelection.startingWith(first)

        then()
        assertEquals(ChannelSelection(BookingChannel.BROWSER, 0), selection)
    }

    @Test
    fun `opens another channel on its first point`() = runUnitTest {
        given()
        val selection = ChannelSelection(BookingChannel.TELEGRAM, 2)

        whenn()
        val switched = selection.withChannel(BookingChannel.BROWSER)

        then()
        assertEquals(ChannelSelection(BookingChannel.BROWSER, 0), switched)
    }

    @Test
    fun `keeps the open point when its channel is picked again`() = runUnitTest {
        given()
        val selection = ChannelSelection(BookingChannel.TELEGRAM, 2)

        whenn()
        val switched = selection.withChannel(BookingChannel.TELEGRAM)

        then()
        assertEquals(selection, switched)
    }

    @Test
    fun `opens the picked point in the current channel`() = runUnitTest {
        given()
        val selection = ChannelSelection(BookingChannel.BROWSER, 0)

        whenn()
        val picked = selection.withPoint(1)

        then()
        assertEquals(ChannelSelection(BookingChannel.BROWSER, 1), picked)
    }
}
