package library.money.api

import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Class created to avoid floating point operations and gain predictable money calculations.
 * Value represented as long in cents.
 *
 * 12525 = 125.25
 * 23000 = 230.00
 * 123123212 = 1231232.12
 * */

@Serializable
data class Money(
    val value: Long,
    val currencyType: SupportedCurrency,
) {

    val currency by lazy { Currency(currencyType.code) }

    constructor(
        value: Double,
        currency: SupportedCurrency,
    ) : this(value.asPreciseLong(), currency)

    constructor(
        value: Float,
        currency: SupportedCurrency,
    ) : this(value.asPreciseLong(), currency)

    operator fun plus(other: Money): Money {
        return Money(value + other.value, currencyType)
    }

    operator fun times(times: Int): Money {
        return Money(value * times, currencyType)
    }

    operator fun times(times: Float): Money {
        val multiplier = times.asPreciseLong()
        val result = value * multiplier / PRECISION_MULTIPLIER
        return Money(result, currencyType)
    }

    operator fun times(times: Double): Money {
        val multiplier = times.asPreciseLong()
        val result = value * multiplier / PRECISION_MULTIPLIER
        return Money(result, currencyType)
    }

    operator fun div(div: Int): Money {
        return Money(value / div, currencyType)
    }

    operator fun div(div: Float): Money {
        val divider = div.asPreciseLong()
        val result = floor(value / divider.toDouble() * PRECISION_MULTIPLIER).toLong()
        return Money(result, currencyType)
    }

    operator fun div(div: Double): Money {
        val divider = div.asPreciseLong()
        val result = floor(value / divider.toDouble() * PRECISION_MULTIPLIER).toLong()
        return Money(result, currencyType)
    }

    override fun toString(): String {
        return currency.format(value)
    }

    fun valueToString(): String {
        return currency.format(value)
            .replace(currency.symbol(), "")
            .trim()
    }

    fun valueToStringWithoutAmountSeparation(): String {
        val sign = if (value < 0) "-" else ""
        val units = abs(value) / PRECISION_MULTIPLIER
        val fraction = (abs(value) % PRECISION_MULTIPLIER).toString().padStart(PRECISION, '0')
        return "$sign$units.$fraction"
    }

    enum class SupportedCurrency(
        val code: String,
        val narrowSymbol: String,
        val symbolPlacement: SymbolPlacement,
    ) {
        UAH("UAH", "₴", SymbolPlacement.AFTER_AMOUNT),
        USD("USD", "$", SymbolPlacement.LOCALE),
        EUR("EUR", "€", SymbolPlacement.LOCALE),
        PLN("PLN", "zł", SymbolPlacement.AFTER_AMOUNT),
        CZK("CZK", "Kč", SymbolPlacement.AFTER_AMOUNT),
        GBP("GBP", "£", SymbolPlacement.LOCALE),
        ;

        companion object {
            fun fromCode(code: String): SupportedCurrency {
                return SupportedCurrency.entries.first { it.code == code }
            }
        }
    }

    enum class SymbolPlacement {
        LOCALE,
        AFTER_AMOUNT,
    }

    companion object {
        private const val PRECISION = 2
        private val PRECISION_MULTIPLIER = 10.0.pow(PRECISION).roundToLong()

        private fun Float.asPreciseLong(): Long {
            return (this * PRECISION_MULTIPLIER).roundToLong()
        }

        private fun Double.asPreciseLong(): Long {
            return (this * PRECISION_MULTIPLIER).roundToLong()
        }
    }
}
