package dev.imranishaq.commerce.feature.checkout.domain

import dev.imranishaq.commerce.feature.checkout.api.CheckoutRepository
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft

fun addressError(address: String): String? =
    if (address.trim().length >= 8) null else "address.tooShort"

class LoadCheckoutAvailabilityUseCase(private val repository: CheckoutRepository) {
    suspend operator fun invoke(): Int = repository.cartItemCount()
}

class PlaceOrderUseCase(private val repository: CheckoutRepository) {
    suspend operator fun invoke(draft: CheckoutDraft) = repository.placeOrder(draft)
}
