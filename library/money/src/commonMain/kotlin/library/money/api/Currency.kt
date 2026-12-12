package library.money.api

expect class Currency(
    code: String,
) {
    fun format(value: Long): String
    fun code(): String
    fun symbol(): String
    fun decimalSeparator(): Char
    fun asString(): String
    override fun equals(other: Any?): Boolean
    override fun hashCode(): Int
}

internal fun narrowSymbolOf(code: String): String? {
    return supportedCurrencyOf(code)?.narrowSymbol
}

internal fun isSymbolAfterAmount(code: String): Boolean {
    return supportedCurrencyOf(code)?.symbolPlacement == Money.SymbolPlacement.AFTER_AMOUNT
}

internal fun withSymbolAfter(amount: String, symbol: String): String {
    return "$amount\u00A0$symbol"
}

private fun supportedCurrencyOf(code: String): Money.SupportedCurrency? {
    return Money.SupportedCurrency.entries.firstOrNull { it.code == code }
}
