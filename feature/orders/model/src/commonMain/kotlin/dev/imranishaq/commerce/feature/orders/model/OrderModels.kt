package dev.imranishaq.commerce.feature.orders.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId

data class OrderSummary(
    val id: OrderId,
    val total: Money,
    val placedAtEpochSeconds: Long,
    val itemCount: Int,
    val imageKeys: List<String>,
)

data class OrderLine(
    val productId: ProductId,
    val variantId: VariantId,
    val title: String,
    val variantLabel: String,
    val price: Money,
    val quantity: Int,
    val imageKey: String,
) {
    val lineTotal: Money get() = price.times(quantity)
}

data class OrderDetails(
    val summary: OrderSummary,
    val lines: List<OrderLine>,
    val address: String,
    val shipping: Money,
)
