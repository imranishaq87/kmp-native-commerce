package dev.imranishaq.commerce.feature.wishlist.domain

import dev.imranishaq.commerce.feature.wishlist.api.WishlistRepository
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot

class ObserveWishlistUseCase(private val repository: WishlistRepository) {
    operator fun invoke() = repository.observe()
}

class ToggleWishlistUseCase(private val repository: WishlistRepository) {
    suspend operator fun invoke(snapshot: WishlistSnapshot) = repository.toggle(snapshot)
}
