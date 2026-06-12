package com.acme.orders.infra

import com.acme.orders.app.OrderRepository
import com.acme.orders.domain.Order
import com.acme.orders.domain.OrderId
import java.util.concurrent.ConcurrentHashMap

/**
 * A simple in-memory adapter for [OrderRepository]. The third-party collection
 * (`ConcurrentHashMap`) is wrapped, never exposed (chapter 8), and the type is
 * thread-safe for the concurrency the app needs (chapter 13).
 */
class InMemoryOrderRepository : OrderRepository {
    private val store = ConcurrentHashMap<OrderId, Order>()

    override fun save(order: Order) {
        store[order.id] = order
    }

    override fun findById(id: OrderId): Order? = store[id]
}
