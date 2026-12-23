package dev.imranishaq.commerce.feature.wishlist.api

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot

interface WishlistRepository {
    suspend fun items(): List<WishlistSnapshot>

    suspend fun toggle(snapshot: WishlistSnapshot): List<WishlistSnapshot>

    suspend fun contains(id: ProductId): Boolean
}
