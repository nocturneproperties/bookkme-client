package me.bookk.core.domain.entity

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookingReferenceTest {

    @Test
    fun `parses seven digits`() = runUnitTest {
        given()
        val text = "4829137"

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertEquals(BookingReference(4829137), reference)
    }

    @Test
    fun `parses the digits as they are shown, with a space`() = runUnitTest {
        given()
        val text = " 482 9137 "

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertEquals(BookingReference(4829137), reference)
    }

    @Test
    fun `does not parse six digits`() = runUnitTest {
        given()
        val text = "482913"

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertNull(reference)
    }

    @Test
    fun `does not parse eight digits`() = runUnitTest {
        given()
        val text = "48291370"

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertNull(reference)
    }

    @Test
    fun `does not parse seven digits starting with zero`() = runUnitTest {
        given()
        val text = "0482913"

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertNull(reference)
    }

    @Test
    fun `does not parse text with letters`() = runUnitTest {
        given()
        val text = "482 91a7"

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertNull(reference)
    }

    @Test
    fun `does not parse a sign`() = runUnitTest {
        given()
        val text = "+482913"

        whenn()
        val reference = BookingReference.parse(text)

        then()
        assertNull(reference)
    }

    @Test
    fun `formats three digits, a space and four digits`() = runUnitTest {
        given()
        val reference = BookingReference(4829137)

        whenn()
        val text = reference.formatted

        then()
        assertEquals("482 9137", text)
    }

    @Test
    fun `reads a wire value inside the range`() = runUnitTest {
        given()
        val value = 1_000_000

        whenn()
        val reference = BookingReference.fromWire(value)

        then()
        assertEquals(BookingReference(1_000_000), reference)
    }

    @Test
    fun `reads no reference from the wire default`() = runUnitTest {
        given()
        val value = 0

        whenn()
        val reference = BookingReference.fromWire(value)

        then()
        assertNull(reference)
    }
}
