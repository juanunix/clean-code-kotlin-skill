package com.acme.orders.app

import com.acme.orders.domain.Card
import com.acme.orders.domain.Cart
import com.acme.orders.domain.Customer
import com.acme.orders.domain.DiscountPolicy
import com.acme.orders.domain.Money
import com.acme.orders.domain.Order
import com.acme.orders.domain.OrderId
import java.time.Clock
import java.util.UUID

/**
 * Outcome of a checkout. Modeling expected failures as a sealed result (chapter
 * 7) forces the caller to handle every case — there is no error code to forget
 * and no exception to leak for an ordinary "card declined".
 */
sealed interface CheckoutResult {
    data class Placed(val order: Order) : CheckoutResult

    data object EmptyCart : CheckoutResult

    data class PaymentDeclined(val reason: String) : CheckoutResult
}

/**
 * Places an order: price the cart, apply discounts, charge the card, persist.
 *
 * Dependencies are injected abstractions (chapter 10 DIP / chapter 11): the
 * gateway, repository, discount policy and even the [Clock] are passed in, so
 * this class is pure policy and fully testable (chapter 9: a fixed clock makes
 * it repeatable; fakes replace the gateway and repository).
 */
class Checkout(
    private val discountPolicy: DiscountPolicy,
    private val paymentGateway: PaymentGateway,
    private val orders: OrderRepository,
    private val clock: Clock,
) {
    /**
     * Each step is one level of abstraction and reads top-to-bottom (chapter 3).
     * Guard clauses keep the happy path flat (chapter 3).
     */
    suspend fun placeOrder(
        cart: Cart,
        customer: Customer,
        card: Card,
    ): CheckoutResult {
        if (cart.isEmpty()) return CheckoutResult.EmptyCart

        val pricing = priceOf(cart, customer)

        return when (val charge = paymentGateway.charge(pricing.total, card)) {
            is ChargeResult.Declined -> CheckoutResult.PaymentDeclined(charge.reason)
            is ChargeResult.Approved ->
                CheckoutResult.Placed(
                    placeAndStore(cart, customer, pricing),
                )
        }
    }

    private fun priceOf(
        cart: Cart,
        customer: Customer,
    ): Pricing {
        val subtotal = cart.subtotal()
        val discount = discountPolicy.discountFor(cart, customer)
        return Pricing(subtotal, discount, total = subtotal - discount)
    }

    private fun placeAndStore(
        cart: Cart,
        customer: Customer,
        pricing: Pricing,
    ): Order {
        val order =
            Order(
                id = OrderId(UUID.randomUUID().toString()),
                customerId = customer.id,
                lines = cart.items,
                subtotal = pricing.subtotal,
                discount = pricing.discount,
                total = pricing.total,
                placedAt = clock.instant(),
            )
        orders.save(order)
        return order
    }

    /** Argument clump (chapter 3): the three money values travel together. */
    private data class Pricing(val subtotal: Money, val discount: Money, val total: Money)
}
