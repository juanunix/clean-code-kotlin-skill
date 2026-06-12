package com.acme.orders

import com.acme.orders.domain.Money
import com.acme.orders.domain.Percentage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * One concept per test, behavior-describing names in backticks (chapter 9).
 * Boundary conditions covered (chapter 17 T5): zero, rounding, negative input.
 */
class MoneyTest {
    @Test
    fun `adds two amounts`() {
        assertEquals(Money.of("30.00"), Money.of("10.00") + Money.of("20.00"))
    }

    @Test
    fun `multiplies by a quantity`() {
        assertEquals(Money.of("36.00"), Money.of("12.00") * 3)
    }

    @Test
    fun `takes a percentage, rounded to cents`() {
        // 15% of 120.00 = 18.00
        assertEquals(Money.of("18.00"), Money.of("120.00").percentage(Percentage(15)))
    }

    @Test
    fun `zero is recognised as zero`() {
        assertTrue(Money.ZERO.isZero())
    }

    @Test
    fun `rejects a negative amount at construction`() {
        assertFailsWith<IllegalArgumentException> { Money.of("-1.00") }
    }
}
