package dev.imranishaq.commerce.feature.orders.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId

data class OrderSummary(
    val id: OrderId,
    val total: Money,
    val placedAtEpochSeconds: Long,
)

data class OrderLine(
    val productId: ProductId,
    val title: String,
    val price: Money,
    val quantity: Int,
)

data class OrderDetails(
    val summary: OrderSummary,
    val lines: List<OrderLine>,
)
