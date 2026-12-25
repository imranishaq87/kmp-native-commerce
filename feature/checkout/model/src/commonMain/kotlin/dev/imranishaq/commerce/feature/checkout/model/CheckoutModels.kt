package dev.imranishaq.commerce.feature.checkout.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.StockProblem
import dev.imranishaq.commerce.core.model.VariantId

data class DeliveryAddress(
    val name: String,
    val street: String,
    val city: String,
    val postalCode: String,
) {
    /** One field per line, as it is stored with the order. */
    fun lines(): String = listOf(name, street, "$city $postalCode").joinToString("\n") { it.trim() }
}

data class CheckoutDraft(
    val address: DeliveryAddress,
    val shippingId: String,
    val paymentMethodId: String,
)

data class CheckoutLine(
    val variantId: VariantId,
    val title: String,
    val variantLabel: String,
    val imageKey: String,
    val quantity: Int,
    val lineTotal: Money,
    val stockProblem: StockProblem? = null,
)

data class ShippingOption(
    val id: String,
    val price: Money,
    val minDays: Int,
    val maxDays: Int,
)

/** Cart contents and delivery choices at the moment checkout opened. */
data class CheckoutSummary(
    val lines: List<CheckoutLine> = emptyList(),
    val subtotal: Money? = null,
    val shippingOptions: List<ShippingOption> = emptyList(),
) {
    val hasStockProblem: Boolean get() = lines.any { it.stockProblem != null }
}

data class PlacedOrder(
    val id: OrderId,
    val total: Money,
)
