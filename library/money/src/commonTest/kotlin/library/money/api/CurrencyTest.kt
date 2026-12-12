package library.money.api

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CurrencyTest {

    private class Fixture(
        code: String = "USD",
    ) {
        val sut = Currency(code)
        val separator = sut.decimalSeparator()
    }

    @Test
    fun `drops the fraction of a whole amount`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val formatted = fixture.sut.format(15000)

        then()
        assertTrue(formatted.contains("150"), formatted)
        assertFalse(formatted.contains("150${fixture.separator}"), formatted)
    }

    @Test
    fun `drops the fraction of a negative whole amount`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val formatted = fixture.sut.format(-15000)

        then()
        assertTrue(formatted.contains("150"), formatted)
        assertFalse(formatted.contains("150${fixture.separator}"), formatted)
    }

    @Test
    fun `keeps both fraction digits when only the last one is zero`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val formatted = fixture.sut.format(10050)

        then()
        assertTrue(formatted.contains("100${fixture.separator}50"), formatted)
    }

    @Test
    fun `keeps both fraction digits when only the first one is zero`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val formatted = fixture.sut.format(10005)

        then()
        assertTrue(formatted.contains("100${fixture.separator}05"), formatted)
    }

    @Test
    fun `uses the narrow symbol of every supported currency`() = runUnitTest {
        given()
        val expected = mapOf(
            "UAH" to "₴",
            "USD" to "$",
            "EUR" to "€",
            "PLN" to "zł",
            "CZK" to "Kč",
            "GBP" to "£",
        )

        whenn()
        val symbols = expected.keys.associateWith { Currency(it).symbol() }

        then()
        assertEquals(expected, symbols)
    }

    @Test
    fun `shows the narrow symbol instead of the code in a formatted amount`() = runUnitTest {
        given()
        val fixture = Fixture("UAH")

        whenn()
        val formatted = fixture.sut.format(15000)

        then()
        assertTrue(formatted.contains("₴"), formatted)
        assertFalse(formatted.contains("UAH"), formatted)
    }

    @Test
    fun `describes itself with its code and narrow symbol`() = runUnitTest {
        given()
        val fixture = Fixture("PLN")

        whenn()
        val description = fixture.sut.asString()

        then()
        assertEquals("PLN (zł)", description)
    }

    @Test
    fun `keeps the platform symbol of a currency the app does not support`() = runUnitTest {
        given()
        val fixture = Fixture("JPY")

        whenn()
        val description = fixture.sut.asString()

        then()
        assertEquals("JPY (${fixture.sut.symbol()})", description)
        assertTrue(fixture.sut.symbol().isNotBlank())
    }

    @Test
    fun `leaves only the amount when the symbol is removed`() = runUnitTest {
        given()
        val money = Money(15000L, Money.SupportedCurrency.CZK)

        whenn()
        val value = money.valueToString()

        then()
        assertFalse(value.contains("Kč"), value)
        assertFalse(value.contains("CZK"), value)
        assertTrue(value.contains("150"), value)
    }

    @Test
    fun `puts the zloty sign after the amount`() = runUnitTest {
        given()
        val fixture = Fixture("PLN")

        whenn()
        val formatted = fixture.sut.format(125000)

        then()
        assertTrue(formatted.endsWith("\u00A0zł"), formatted)
        assertTrue(formatted.first().isDigit(), formatted)
    }

    @Test
    fun `puts the hryvnia sign after the amount`() = runUnitTest {
        given()
        val fixture = Fixture("UAH")

        whenn()
        val formatted = fixture.sut.format(125000)

        then()
        assertTrue(formatted.endsWith("\u00A0₴"), formatted)
        assertTrue(formatted.first().isDigit(), formatted)
    }

    @Test
    fun `puts the koruna sign after the amount`() = runUnitTest {
        given()
        val fixture = Fixture("CZK")

        whenn()
        val formatted = fixture.sut.format(125000)

        then()
        assertTrue(formatted.endsWith("\u00A0Kč"), formatted)
        assertTrue(formatted.first().isDigit(), formatted)
    }

    @Test
    fun `keeps the minus in front of an amount with the sign after it`() = runUnitTest {
        given()
        val fixture = Fixture("PLN")

        whenn()
        val formatted = fixture.sut.format(-15000)

        then()
        assertTrue(formatted.startsWith("-"), formatted)
        assertTrue(formatted.endsWith("\u00A0zł"), formatted)
    }

    @Test
    fun `keeps the fraction of an amount with the sign after it`() = runUnitTest {
        given()
        val fixture = Fixture("PLN")

        whenn()
        val formatted = fixture.sut.format(10050)

        then()
        assertTrue(formatted.startsWith("100${fixture.separator}50"), formatted)
    }

    @Test
    fun `drops the fraction of a whole amount with the sign after it`() = runUnitTest {
        given()
        val fixture = Fixture("PLN")

        whenn()
        val formatted = fixture.sut.format(15000)

        then()
        assertTrue(formatted.startsWith("150\u00A0"), formatted)
    }
}
