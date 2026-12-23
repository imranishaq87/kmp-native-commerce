package dev.imranishaq.commerce.feature.cart.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId

data class CartProductSnapshot(
    val id: ProductId,
    val title: String,
    val price: Money,
)

data class CartLine(
    val snapshot: CartProductSnapshot,
    val quantity: Int,
) {
    val lineTotal: Money get() = snapshot.price.times(quantity)
}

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

fun Cart.add(snapshot: CartProductSnapshot): Cart {
    val existingCurrency = lines.firstOrNull()?.snapshot?.price?.currency
    require(existingCurrency == null || existingCurrency == snapshot.price.currency) { "Mixed currencies" }
    val current = lines.firstOrNull { it.snapshot.id == snapshot.id }
    val next = if (current == null) {
        lines + CartLine(snapshot, 1)
    } else {
        lines.map { if (it.snapshot.id == snapshot.id) it.copy(quantity = it.quantity + 1) else it }
    }
    return Cart(next)
}

fun Cart.changeQuantity(id: ProductId, quantity: Int): Cart {
    if (quantity <= 0) return Cart(lines.filterNot { it.snapshot.id == id })
    return Cart(lines.map { if (it.snapshot.id == id) it.copy(quantity = quantity) else it })
}
