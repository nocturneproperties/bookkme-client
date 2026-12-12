package library.money.api

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.currentLocale
import platform.Foundation.numberWithDouble

actual class Currency actual constructor(
    private val code: String,
) {
    private val symbol = narrowSymbolOf(code) ?: localeFormatter().currencySymbol

    private val isSymbolAfterAmount = isSymbolAfterAmount(code)

    private val fractionFormatter = formatter()

    private val wholeFormatter = formatter().apply {
        minimumFractionDigits = 0u
        maximumFractionDigits = 0u
    }

    actual fun code(): String {
        return code
    }

    actual fun format(value: Long): String {
        val doubleValue = value / 100.0
        val formatter = if (value % 100 == 0L) wholeFormatter else fractionFormatter
        val formatted = formatter.stringFromNumber(
            NSNumber.Companion.numberWithDouble(doubleValue),
        ).orEmpty()
        return if (isSymbolAfterAmount) withSymbolAfter(formatted, symbol) else formatted
    }

    actual fun symbol(): String {
        return symbol
    }

    actual fun decimalSeparator(): Char {
        return fractionFormatter.decimalSeparator().firstOrNull() ?: '.'
    }

    actual fun asString(): String {
        return "$code ($symbol)"
    }

    actual override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other !is Currency) return false
        return other.code() == code()
    }

    actual override fun hashCode(): Int {
        return code().hashCode()
    }

    private fun formatter(): NSNumberFormatter {
        return if (isSymbolAfterAmount) {
            amountFormatter()
        } else {
            localeFormatter().apply { currencySymbol = symbol }
        }
    }

    private fun amountFormatter(): NSNumberFormatter {
        return NSNumberFormatter().apply {
            numberStyle = NSNumberFormatterDecimalStyle
            locale = NSLocale.Companion.currentLocale
            minimumFractionDigits = 2u
            maximumFractionDigits = 2u
        }
    }

    private fun localeFormatter(): NSNumberFormatter {
        return NSNumberFormatter().apply {
            numberStyle = NSNumberFormatterCurrencyStyle
            currencyCode = code
            locale = NSLocale.Companion.currentLocale
        }
    }
}
