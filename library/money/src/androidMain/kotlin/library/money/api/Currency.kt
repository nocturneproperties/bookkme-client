package library.money.api

import org.joda.money.CurrencyUnit
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat

actual class Currency actual constructor(
    code: String,
) {
    private val currencyUnit: CurrencyUnit = CurrencyUnit.of(code)
    private val symbol = narrowSymbolOf(code) ?: currencyUnit.symbol
    private val isSymbolAfterAmount = isSymbolAfterAmount(code)
    private val fractionFormatter by lazy { formatter(currencyUnit.decimalPlaces) }
    private val wholeFormatter by lazy { formatter(0) }

    actual fun code(): String {
        return currencyUnit.code
    }

    actual fun format(value: Long): String {
        var divider = 1
        repeat(currencyUnit.decimalPlaces) {
            divider *= 10
        }
        val doubleValue = value / divider.toDouble()
        val formatter = if (value % divider == 0L) wholeFormatter else fractionFormatter
        val formatted = formatter.format(doubleValue)
        return if (isSymbolAfterAmount) withSymbolAfter(formatted, symbol) else formatted
    }

    actual fun symbol(): String {
        return symbol
    }

    actual fun decimalSeparator(): Char {
        return DecimalFormatSymbols.getInstance().decimalSeparator
    }

    actual fun asString(): String {
        return "${currencyUnit.code} ($symbol)"
    }

    actual override fun equals(other: Any?): Boolean {
        if (other == null) return false
        if (other !is Currency) return false
        return other.code() == code()
    }

    actual override fun hashCode(): Int {
        return code().hashCode()
    }

    private fun formatter(fractionDigits: Int): NumberFormat {
        val format = if (isSymbolAfterAmount) NumberFormat.getNumberInstance() else symbolFormat()
        return format.apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
    }

    private fun symbolFormat(): NumberFormat {
        return (NumberFormat.getCurrencyInstance() as DecimalFormat).apply {
            currency = java.util.Currency.getInstance(currencyUnit.code)
            decimalFormatSymbols = decimalFormatSymbols.apply { currencySymbol = symbol }
        }
    }
}
