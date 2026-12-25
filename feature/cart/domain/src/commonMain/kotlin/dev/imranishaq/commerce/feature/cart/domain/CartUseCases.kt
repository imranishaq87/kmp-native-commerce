package dev.imranishaq.commerce.feature.cart.domain

import dev.imranishaq.commerce.core.model.StockSource
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.feature.cart.api.CartRepository
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot

class ObserveCartUseCase(private val repository: CartRepository) {
    operator fun invoke() = repository.observe()
}

class CheckStockUseCase(private val stock: StockSource) {
    suspend operator fun invoke(ids: Set<VariantId>) = stock.available(ids)
}

class AddToCartUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(snapshot: CartProductSnapshot) = repository.add(snapshot)
}

class ChangeCartQuantityUseCase(private val repository: CartRepository) {
    suspend operator fun invoke(id: VariantId, delta: Int) = repository.stepQuantity(id, delta)

    suspend fun remove(id: VariantId) = repository.remove(id)
}
