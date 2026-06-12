package com.acme.orders.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * A monetary amount. Uses [BigDecimal] — never [Double] — for currency math
 * (chapter 17, heuristic G26 "Be precise").
 *
 * Immutable value object: arithmetic returns a new [Money]; nothing mutates.
 * Every amount is normalized to two decimal places through [wrap], so equality
 * is reliable ([BigDecimal.equals] is scale-sensitive: `18.00 != 18.0000`).
 */
@JvmInline
value class Money private constructor(val amount: BigDecimal) : Comparable<Money> {
    operator fun plus(other: Money) = wrap(amount + other.amount)

    operator fun minus(other: Money) = wrap(amount - other.amount)

    operator fun times(quantity: Int) = wrap(amount * quantity.toBigDecimal())

    fun percentage(percent: Percentage): Money = wrap(amount * percent.asFraction)

    fun isZero(): Boolean = amount.signum() == 0

    fun isNegative(): Boolean = amount.signum() < 0

    override fun compareTo(other: Money): Int = amount.compareTo(other.amount)

    override fun toString(): String = "$amount"

    companion object {
        val ZERO: Money = wrap(BigDecimal.ZERO)

        fun of(amount: BigDecimal): Money {
            require(amount.signum() >= 0) { "Money cannot be negative: $amount" }
            return wrap(amount)
        }

        fun of(amount: String): Money = of(BigDecimal(amount))

        private fun wrap(raw: BigDecimal): Money = Money(raw.setScale(2, RoundingMode.HALF_EVEN))
    }
}
