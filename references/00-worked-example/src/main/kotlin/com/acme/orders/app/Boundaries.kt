package com.acme.orders.app

import com.acme.orders.domain.Card
import com.acme.orders.domain.Money
import com.acme.orders.domain.Order
import com.acme.orders.domain.OrderId

// Boundary abstractions the application OWNS (chapter 8). The domain/app layer
// depends on these interfaces; concrete adapters (Stripe, Postgres, ...) live in
// `infra` and depend inward. This is Dependency Inversion (chapter 10) applied
// at the system seams (chapter 11).

/** Result of attempting to charge a card. A sealed type, not a boolean+message. */
sealed interface ChargeResult {
    data class Approved(val authCode: String) : ChargeResult

    data class Declined(val reason: String) : ChargeResult
}

/** Phrased in OUR domain, not the vendor's API (chapter 8). */
fun interface PaymentGateway {
    suspend fun charge(
        amount: Money,
        card: Card,
    ): ChargeResult
}

interface OrderRepository {
    fun save(order: Order)

    fun findById(id: OrderId): Order?
}
