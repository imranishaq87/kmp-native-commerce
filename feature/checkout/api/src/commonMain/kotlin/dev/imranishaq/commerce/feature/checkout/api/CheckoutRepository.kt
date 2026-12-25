package dev.imranishaq.commerce.feature.checkout.api

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.CheckoutSummary
import dev.imranishaq.commerce.feature.checkout.model.PlacedOrder

sealed interface CheckoutResult {
    data class Ok(val order: PlacedOrder) : CheckoutResult
    data class Err(val error: AppError) : CheckoutResult
}

interface CheckoutRepository {
    suspend fun summary(): CheckoutSummary

    suspend fun placeOrder(draft: CheckoutDraft): CheckoutResult
}
