package com.acme.orders.domain

import java.math.BigDecimal

/**
 * A percentage in the range 0..100. Validated at construction (chapter 7:
 * fail fast at the boundary with `require`), so the rest of the code can trust it.
 */
@JvmInline
value class Percentage(val value: Int) {
    init {
        require(value in 0..MAX) { "Percentage must be in 0..$MAX, was $value" }
    }

    /** e.g. 15% -> 0.15, used by [Money.percentage]. */
    val asFraction: BigDecimal
        get() = value.toBigDecimal().divide(HUNDRED)

    companion object {
        val ZERO = Percentage(0)
        private const val MAX = 100
        private val HUNDRED = BigDecimal(MAX)
    }
}
