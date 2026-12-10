package me.bookk.feature.analytics.data.remote.model

import library.money.api.Money

internal class RemoteAmounts(
    private val currency: Money.SupportedCurrency,
    private val scale: Int,
) {
    fun money(amount: Long): Money {
        return Money(toCents(amount), currency)
    }

    private fun toCents(amount: Long): Long {
        return when {
            scale < CENTS_SCALE -> amount * powerOfTen(CENTS_SCALE - scale)
            scale > CENTS_SCALE -> amount / powerOfTen(scale - CENTS_SCALE)
            else -> amount
        }
    }

    private fun powerOfTen(exponent: Int): Long {
        return (1..exponent).fold(1L) { power, _ -> power * 10 }
    }

    private companion object {
        const val CENTS_SCALE = 2
    }
}
