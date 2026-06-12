package com.acme.orders.domain

/**
 * Typed identifiers. Wrapping a raw [Long]/[String] in a `value class` makes it
 * impossible to pass a [ProductId] where a [CustomerId] is expected — the
 * compiler enforces it, at zero runtime cost (chapter 6: value objects over
 * primitives; chapter 17: fixes "primitive obsession").
 */
@JvmInline
value class CustomerId(val value: Long)

@JvmInline
value class ProductId(val value: Long)

@JvmInline
value class OrderId(val value: String)
