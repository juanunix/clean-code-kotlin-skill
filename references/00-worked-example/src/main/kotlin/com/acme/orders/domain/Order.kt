package com.acme.orders.domain

import java.time.Instant

/**
 * A placed order. Immutable record of what was charged (chapter 6: value/DTO).
 * [total] is stored, not recomputed, so it reflects the prices at purchase time.
 */
data class Order(
    val id: OrderId,
    val customerId: CustomerId,
    val lines: List<CartItem>,
    val subtotal: Money,
    val discount: Money,
    val total: Money,
    val placedAt: Instant,
)
