package library.money.api

actual class Currency actual constructor(
    private val code: String,
) {
    private val isSymbolAfterAmount = isSymbolAfterAmount(code)
    private val fractionFormatter = Intl.NumberFormat(
        options = formatOptions(code, isSymbolAfterAmount, fractionDigits = 2),
    )
    private val wholeFormatter = Intl.NumberFormat(
        options = formatOptions(code, isSymbolAfterAmount, fractionDigits = 0),
    )

    private val symbol = narrowSymbolOf(code) ?: fractionFormatter.part("currency") ?: code

    actual fun code(): String {
        return code
    }

    actual fun format(value: Long): String {
        val formatter = if (value % 100 == 0L) wholeFormatter else fractionFormatter
        val formatted = formatter.format(value / 100.0)
        return if (isSymbolAfterAmount) withSymbolAfter(formatted, symbol) else formatted
    }

    actual fun symbol(): String {
        return symbol
    }

    actual fun decimalSeparator(): Char {
        return Intl.NumberFormat().part("decimal")?.firstOrNull() ?: '.'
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
}

private fun formatOptions(
    code: String,
    isSymbolAfterAmount: Boolean,
    fractionDigits: Int,
): dynamic {
    val options: dynamic = js("({})")
    if (isSymbolAfterAmount) {
        options.style = "decimal"
    } else {
        options.style = "currency"
        options.currency = code
        options.currencyDisplay = "narrowSymbol"
    }
    options.minimumFractionDigits = fractionDigits
    options.maximumFractionDigits = fractionDigits
    return options
}

private fun Intl.NumberFormat.part(type: String): String? {
    return formatToParts(1.5).firstOrNull { it.type == type }?.value
}
