package com.acme.orders.domain

/** A product available for purchase. */
data class Product(
    val id: ProductId,
    val name: String,
    val unitPrice: Money,
)

/**
 * One line in a cart. Behavior ([subtotal]) lives next to the data it needs
 * (chapter 17 G14), so no caller has to remember "price times quantity".
 */
data class CartItem(
    val product: Product,
    val quantity: Int,
) {
    init {
        require(quantity > 0) { "Quantity must be positive, was $quantity" }
    }

    fun subtotal(): Money = product.unitPrice * quantity
}

/**
 * A shopping cart. Immutable: [withItem] returns a new cart rather than mutating
 * (chapter 13: prefer immutability). Exposes a read-only [items] view over a
 * private backing list (chapter 6 / chapter 17 Kotlin smell: don't expose mutable state).
 */
class Cart private constructor(private val backing: List<CartItem>) {
    val items: List<CartItem> get() = backing

    fun isEmpty(): Boolean = backing.isEmpty()

    fun withItem(item: CartItem): Cart = Cart(backing + item)

    /** Sum of every line — stated once, here (chapter 12: no duplication). */
    fun subtotal(): Money = backing.fold(Money.ZERO) { running, item -> running + item.subtotal() }

    companion object {
        fun empty(): Cart = Cart(emptyList())

        fun of(items: List<CartItem>): Cart = Cart(items.toList())
    }
}
