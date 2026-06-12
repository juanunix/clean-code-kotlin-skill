package com.acme.orders.app

import com.acme.orders.domain.Card
import com.acme.orders.domain.Cart
import com.acme.orders.domain.CartItem
import com.acme.orders.domain.Customer
import com.acme.orders.domain.CustomerId
import com.acme.orders.domain.LoyaltyDiscount
import com.acme.orders.domain.Money
import com.acme.orders.domain.Percentage
import com.acme.orders.domain.Product
import com.acme.orders.domain.ProductId
import com.acme.orders.domain.Tier
import com.acme.orders.infra.FakePaymentGateway
import com.acme.orders.infra.InMemoryOrderRepository
import com.acme.orders.infra.LoggingPaymentGateway
import kotlinx.coroutines.runBlocking
import java.time.Clock

private const val LOYALTY_DISCOUNT_PERCENT = 15 // named, not a magic number (G25)
private const val SAMPLE_CUSTOMER_ID = 42L
private const val SAMPLE_QUANTITY = 2

/**
 * Composition root (chapter 11): the ONE place that knows concrete types and
 * wires the object graph. Everything downstream only receives what it needs and
 * stays ignorant of how it was assembled. `runBlocking` is acceptable here at
 * the very edge of the program (chapter 13).
 */
fun main(): Unit =
    runBlocking {
        // Composition root: only here are concrete types known and wired.
        val checkout =
            Checkout(
                discountPolicy = LoyaltyDiscount(Percentage(LOYALTY_DISCOUNT_PERCENT)),
                paymentGateway = LoggingPaymentGateway(FakePaymentGateway()),
                orders = InMemoryOrderRepository(),
                clock = Clock.systemUTC(),
            )
        runSampleCheckout(checkout)
    }

/**
 * A sample run, kept separate from the wiring so each function does one thing
 * (chapter 3) and construction stays separate from use (chapter 11).
 */
private suspend fun runSampleCheckout(checkout: Checkout) {
    val keyboard = Product(ProductId(1), "Mechanical keyboard", Money.of("120.00"))
    val cart = Cart.empty().withItem(CartItem(keyboard, quantity = SAMPLE_QUANTITY))
    val customer = Customer(CustomerId(SAMPLE_CUSTOMER_ID), Tier.GOLD, isActive = true)

    when (val result = checkout.placeOrder(cart, customer, Card("tok_visa_4242"))) {
        is CheckoutResult.Placed ->
            println("Order ${result.order.id.value} placed for ${result.order.total}")
        is CheckoutResult.PaymentDeclined ->
            println("Declined: ${result.reason}")
        CheckoutResult.EmptyCart ->
            println("Nothing to check out")
    }
}
