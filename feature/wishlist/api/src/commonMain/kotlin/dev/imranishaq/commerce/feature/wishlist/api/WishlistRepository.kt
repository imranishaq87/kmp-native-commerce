package dev.imranishaq.commerce.feature.wishlist.api

import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import kotlinx.coroutines.flow.Flow

interface WishlistRepository {
    /** Emits the saved items now and after every committed change. */
    fun observe(): Flow<List<WishlistSnapshot>>

    suspend fun toggle(snapshot: WishlistSnapshot)
}
