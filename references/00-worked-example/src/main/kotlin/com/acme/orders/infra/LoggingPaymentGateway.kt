package com.acme.orders.infra

import com.acme.orders.app.ChargeResult
import com.acme.orders.app.PaymentGateway
import com.acme.orders.domain.Card
import com.acme.orders.domain.Money

/**
 * A decorator that adds the cross-cutting concern of logging WITHOUT touching
 * the domain or the real adapter (chapter 11). Kotlin interface delegation
 * (`by`) means we only override the one method we want to wrap.
 */
class LoggingPaymentGateway(
    private val delegate: PaymentGateway,
    private val log: (String) -> Unit = ::println,
) : PaymentGateway by delegate {
    override suspend fun charge(
        amount: Money,
        card: Card,
    ): ChargeResult {
        log("Charging $amount to card ****${card.lastFour}")
        return delegate.charge(amount, card).also { result ->
            log("Charge result: $result")
        }
    }
}
