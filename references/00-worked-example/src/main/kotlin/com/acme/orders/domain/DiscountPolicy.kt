package com.acme.orders.domain

/**
 * Strategy for computing a discount (chapter 6: behavior behind an abstraction;
 * chapter 10: Open/Closed — add a new policy by adding a class, never by editing
 * the existing ones or a central `when`).
 */
fun interface DiscountPolicy {
    fun discountFor(
        cart: Cart,
        customer: Customer,
    ): Money
}

/** No discount. A Null-Object (chapter 7) so callers never special-case "none". */
object NoDiscount : DiscountPolicy {
    override fun discountFor(
        cart: Cart,
        customer: Customer,
    ): Money = Money.ZERO
}

/** A flat percentage off the subtotal for eligible loyalty customers. */
class LoyaltyDiscount(private val rate: Percentage) : DiscountPolicy {
    override fun discountFor(
        cart: Cart,
        customer: Customer,
    ): Money =
        if (customer.isEligibleForLoyaltyDiscount()) {
            cart.subtotal().percentage(rate)
        } else {
            Money.ZERO
        }
}

/**
 * Composes several policies and applies the most generous one. Demonstrates
 * composition over inheritance (chapter 10) — new combinations need no new
 * subclasses.
 */
class BestOfDiscount(private val policies: List<DiscountPolicy>) : DiscountPolicy {
    override fun discountFor(
        cart: Cart,
        customer: Customer,
    ): Money =
        policies
            .map { it.discountFor(cart, customer) }
            .maxByOrNull { it.amount } ?: Money.ZERO
}
