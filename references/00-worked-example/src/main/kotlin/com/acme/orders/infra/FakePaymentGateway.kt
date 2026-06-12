package com.acme.orders.infra

import com.acme.orders.app.ChargeResult
import com.acme.orders.app.PaymentGateway
import com.acme.orders.domain.Card
import com.acme.orders.domain.Money

/**
 * A real adapter would translate a vendor SDK (Stripe, Adyen, ...) and its
 * exceptions into our [ChargeResult] at the boundary (chapter 8). For a runnable
 * example we ship a deterministic fake: it approves everything except a card
 * flagged for decline. The point is that [Checkout] cannot tell the difference —
 * it depends only on the [PaymentGateway] abstraction.
 */
class FakePaymentGateway(
    private val declinedTokens: Set<String> = emptySet(),
) : PaymentGateway {
    override suspend fun charge(
        amount: Money,
        card: Card,
    ): ChargeResult =
        if (card.token in declinedTokens) {
            ChargeResult.Declined("Card declined by issuer")
        } else {
            ChargeResult.Approved(authCode = "AUTH-${card.lastFour}")
        }
}
