package com.rodwan.sharedkernel.domain.valueobjects

import java.math.BigDecimal
import java.util.Currency

data class Money(
    val amount: BigDecimal,
    val currency: Currency = Currency.getInstance("USD"),
) : Comparable<Money> {
    init {
        require(amount >= BigDecimal.ZERO) { "Amount cannot be negative" }
    }

    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        return Money(amount + other.amount, currency)
    }

    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        return Money(amount - other.amount, currency)
    }

    operator fun times(multiplier: Int): Money = Money(amount * BigDecimal(multiplier), currency)

    override fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return amount.compareTo(other.amount)
    }

    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) {
            "Cannot operate on different currencies: $currency and ${other.currency}"
        }
    }

    companion object {
        fun zero(currency: Currency = Currency.getInstance("USD")) = Money(BigDecimal.ZERO, currency)
    }
}
