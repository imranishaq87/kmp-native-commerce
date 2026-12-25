package dev.imranishaq.commerce.feature.cart.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId

/** What the shopper chose, copied when it was added. [variantLabel] is empty when there was nothing to choose. */
data class CartProductSnapshot(
    val id: ProductId,
    val variantId: VariantId,
    val title: String,
    val variantLabel: String,
    val price: Money,
    val imageKey: String = "",
)

data class CartLine(
    val snapshot: CartProductSnapshot,
    val quantity: Int,
) {
    val lineTotal: Money get() = snapshot.price.times(quantity)
}

/** Holds one line for each variant, so two colors of a product are two lines. */
data class Cart(
    val lines: List<CartLine>,
) {
    val itemCount: Int get() = lines.sumOf { it.quantity }

    fun total(): Money? {
        if (lines.isEmpty()) return null
        val currency = lines.first().snapshot.price.currency
        if (lines.any { it.snapshot.price.currency != currency }) return null
        val minor = lines.sumOf { it.lineTotal.minor }
        return Money(minor, currency)
    }
}

/**
 * One order has one currency. Lines in another one were saved before the store changed, and can no
 * longer be bought, so they make way for the new item.
 */
fun Cart.add(snapshot: CartProductSnapshot): Cart {
    val lines = lines.filter { it.snapshot.price.currency == snapshot.price.currency }
    val current = lines.firstOrNull { it.snapshot.variantId == snapshot.variantId }
    val next = if (current == null) {
        lines + CartLine(snapshot, 1)
    } else {
        lines.map { if (it.snapshot.variantId == snapshot.variantId) it.copy(quantity = it.quantity + 1) else it }
    }
    return Cart(next)
}

fun Cart.changeQuantity(id: VariantId, quantity: Int): Cart {
    if (quantity <= 0) return Cart(lines.filterNot { it.snapshot.variantId == id })
    return Cart(lines.map { if (it.snapshot.variantId == id) it.copy(quantity = quantity) else it })
}

fun Cart.stepQuantity(id: VariantId, delta: Int): Cart {
    val line = lines.firstOrNull { it.snapshot.variantId == id } ?: return this
    return changeQuantity(id, line.quantity + delta)
}
