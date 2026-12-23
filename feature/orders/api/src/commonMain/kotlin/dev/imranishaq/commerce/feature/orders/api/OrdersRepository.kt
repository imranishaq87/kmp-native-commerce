package dev.imranishaq.commerce.feature.orders.api

import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.feature.orders.model.OrderDetails
import dev.imranishaq.commerce.feature.orders.model.OrderSummary

interface OrdersRepository {
    suspend fun orders(): List<OrderSummary>

    suspend fun order(id: OrderId): OrderDetails?
}
