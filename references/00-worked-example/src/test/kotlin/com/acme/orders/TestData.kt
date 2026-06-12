package com.acme.orders

import com.acme.orders.domain.Cart
import com.acme.orders.domain.CartItem
import com.acme.orders.domain.Customer
import com.acme.orders.domain.CustomerId
import com.acme.orders.domain.Money
import com.acme.orders.domain.Product
import com.acme.orders.domain.ProductId
import com.acme.orders.domain.Tier

/**
 * A tiny domain-specific testing language (chapter 9): builders with sensible
 * defaults so each test overrides ONLY what matters and reads at the level of
 * the domain, not the plumbing.
 */
object TestData {
    fun customer(
        tier: Tier = Tier.STANDARD,
        isActive: Boolean = true,
        id: Long = 1,
    ): Customer = Customer(CustomerId(id), tier, isActive)

    fun product(
        price: String = "10.00",
        name: String = "Widget",
        id: Long = 1,
    ): Product = Product(ProductId(id), name, Money.of(price))

    fun cartOf(vararg lines: Pair<String, Int>): Cart =
        Cart.of(lines.map { (price, qty) -> CartItem(product(price = price), qty) })
}
