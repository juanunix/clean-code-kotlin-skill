package com.acme.orders

import com.acme.orders.app.Checkout
import com.acme.orders.app.CheckoutResult
import com.acme.orders.domain.Card
import com.acme.orders.domain.Cart
import com.acme.orders.domain.DiscountPolicy
import com.acme.orders.domain.LoyaltyDiscount
import com.acme.orders.domain.Money
import com.acme.orders.domain.NoDiscount
import com.acme.orders.domain.Percentage
import com.acme.orders.domain.Tier
import com.acme.orders.infra.FakePaymentGateway
import com.acme.orders.infra.InMemoryOrderRepository
import kotlinx.coroutines.test.runTest
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

/**
 * Tests follow Given–When–Then (chapter 9). Time is injected via a fixed Clock
 * so the test is repeatable (FIRST). Fakes stand in for the gateway/repository,
 * which is only possible because [Checkout] depends on abstractions (chapter 10).
 */
class CheckoutTest {
    private val fixedClock = Clock.fixed(Instant.parse("2026-06-12T00:00:00Z"), ZoneOffset.UTC)
    private val repository = InMemoryOrderRepository()

    private fun checkout(
        gateway: FakePaymentGateway = FakePaymentGateway(),
        discount: DiscountPolicy = NoDiscount,
    ) = Checkout(discount, gateway, repository, fixedClock)

    @Test
    fun `places an order and charges the discounted total`() =
        runTest {
            // Given a gold customer and a 15% loyalty discount
            val customer = TestData.customer(tier = Tier.GOLD)
            val cart = TestData.cartOf("100.00" to 1)
            val sut = checkout(discount = LoyaltyDiscount(Percentage(15)))

            // When
            val result = sut.placeOrder(cart, customer, Card("tok_ok"))

            // Then the order is placed with subtotal 100, discount 15, total 85
            val placed = assertIs<CheckoutResult.Placed>(result)
            assertEquals(Money.of("100.00"), placed.order.subtotal)
            assertEquals(Money.of("15.00"), placed.order.discount)
            assertEquals(Money.of("85.00"), placed.order.total)
        }

    @Test
    fun `standard customers get no loyalty discount`() =
        runTest {
            val sut = checkout(discount = LoyaltyDiscount(Percentage(15)))

            val result =
                sut.placeOrder(
                    TestData.cartOf("100.00" to 1),
                    TestData.customer(tier = Tier.STANDARD),
                    Card("tok_ok"),
                )

            assertEquals(Money.of("100.00"), assertIs<CheckoutResult.Placed>(result).order.total)
        }

    @Test
    fun `persists the placed order`() =
        runTest {
            val result =
                checkout().placeOrder(
                    TestData.cartOf("40.00" to 2),
                    TestData.customer(),
                    Card("tok_ok"),
                )

            val placed = assertIs<CheckoutResult.Placed>(result)
            assertNotNull(repository.findById(placed.order.id))
        }

    @Test
    fun `returns EmptyCart for an empty cart and charges nothing`() =
        runTest {
            val result = checkout().placeOrder(Cart.empty(), TestData.customer(), Card("tok_ok"))

            assertEquals(CheckoutResult.EmptyCart, result)
        }

    @Test
    fun `surfaces a declined payment as PaymentDeclined`() =
        runTest {
            val sut = checkout(gateway = FakePaymentGateway(declinedTokens = setOf("tok_bad")))

            val result =
                sut.placeOrder(
                    TestData.cartOf("10.00" to 1),
                    TestData.customer(),
                    Card("tok_bad"),
                )

            assertIs<CheckoutResult.PaymentDeclined>(result)
        }
}
