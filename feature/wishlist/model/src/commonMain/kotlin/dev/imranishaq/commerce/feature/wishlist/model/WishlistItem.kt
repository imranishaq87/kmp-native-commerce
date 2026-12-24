package dev.imranishaq.commerce.feature.wishlist.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId

data class WishlistSnapshot(
    val id: ProductId,
    val title: String,
    val price: Money,
    val imageKey: String = "",
)
