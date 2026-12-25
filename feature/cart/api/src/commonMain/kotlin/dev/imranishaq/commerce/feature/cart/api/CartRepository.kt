package dev.imranishaq.commerce.feature.cart.api

import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import kotlinx.coroutines.flow.Flow

/** Each write is atomic. [observe] reports every committed change, including a cart cleared by checkout. */
interface CartRepository {
    fun observe(): Flow<Cart>

    suspend fun add(snapshot: CartProductSnapshot)

    /** Changes a line by [delta] from its stored quantity. A result of zero or less removes the line. */
    suspend fun stepQuantity(id: VariantId, delta: Int)

    suspend fun remove(id: VariantId)
}
