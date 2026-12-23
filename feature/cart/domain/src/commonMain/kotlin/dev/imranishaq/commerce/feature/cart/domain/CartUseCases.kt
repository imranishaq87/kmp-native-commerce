package dev.imranishaq.commerce.feature.cart.domain

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.cart.api.CartRepository
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot

class LoadCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke() = repository.cart()
}

class AddToCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(snapshot: CartProductSnapshot) = repository.add(snapshot)
}

class ChangeCartQuantityUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(id: ProductId, quantity: Int) = repository.changeQuantity(id, quantity)
}
