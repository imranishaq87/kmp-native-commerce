package dev.imranishaq.commerce.feature.checkout.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId

data class CheckoutDraft(
    val address: String,
    val shippingId: String,
    val paymentMethodId: String,
)

data class PlacedOrder(
    val id: OrderId,
    val total: Money,
)
