package dev.imranishaq.commerce.feature.wishlist.domain

import dev.imranishaq.commerce.feature.wishlist.api.WishlistRepository
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot

class LoadWishlistUseCase(private val repository: WishlistRepository) {
    suspend operator fun invoke() = repository.items()
}

class ToggleWishlistUseCase(private val repository: WishlistRepository) {
    suspend operator fun invoke(snapshot: WishlistSnapshot) = repository.toggle(snapshot)
}
