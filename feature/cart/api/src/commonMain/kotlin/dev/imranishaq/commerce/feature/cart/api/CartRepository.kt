package dev.imranishaq.commerce.feature.cart.api

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot

interface CartRepository {
    suspend fun cart(): Cart

    suspend fun add(snapshot: CartProductSnapshot): Cart

    suspend fun changeQuantity(id: ProductId, quantity: Int): Cart

    suspend fun clear()
}
