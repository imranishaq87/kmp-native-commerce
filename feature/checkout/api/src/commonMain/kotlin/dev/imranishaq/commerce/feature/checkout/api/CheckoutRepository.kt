package dev.imranishaq.commerce.feature.checkout.api

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.CheckoutSummary
import dev.imranishaq.commerce.feature.checkout.model.PlacedOrder

sealed interface CheckoutResult {
    data class Ok(val order: PlacedOrder) : CheckoutResult

    /** Nothing was ordered. [summary] marks the lines that cannot be bought as they are. */
    data class StockChanged(val summary: CheckoutSummary) : CheckoutResult
    data class Err(val error: AppError) : CheckoutResult
}

interface CheckoutRepository {
    /** The unfinished form. It is held in memory only, and a placed order clears it. */
    fun rememberedDraft(): CheckoutDraft?

    /** Replaces the unfinished form. Null forgets it. */
    fun rememberDraft(draft: CheckoutDraft?)

    suspend fun summary(): CheckoutSummary

    /** Marks lines that exceed current stock. Returns [summary] unchanged when stock cannot be read. */
    suspend fun checkStock(summary: CheckoutSummary): CheckoutSummary

    /** Checks stock again first. An order is not placed when stock is short or cannot be read. */
    suspend fun placeOrder(draft: CheckoutDraft): CheckoutResult
}
