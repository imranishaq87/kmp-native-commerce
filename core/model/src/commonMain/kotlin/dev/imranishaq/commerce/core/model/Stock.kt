package dev.imranishaq.commerce.core.model

/**
 * Tells how many of each variant can be bought now. The cart and checkout ask through this
 * contract because they do not depend on the catalog. `:bootstrap` supplies the implementation.
 */
fun interface StockSource {
    suspend fun available(ids: Set<VariantId>): StockResult
}

sealed interface StockResult {
    /** Holds every requested id. A variant that is no longer sold has zero. */
    data class Known(val levels: Map<VariantId, Int>) : StockResult

    data class Failed(val error: AppError) : StockResult
}

/** Why a line cannot be ordered as it is. */
sealed interface StockProblem {
    data object SoldOut : StockProblem

    data class OnlyLeft(val available: Int) : StockProblem
}

/** Returns null when [wanted] can be bought, or when the level is not known yet. */
fun stockProblem(wanted: Int, available: Int?): StockProblem? = when {
    available == null || wanted <= available -> null
    available <= 0 -> StockProblem.SoldOut
    else -> StockProblem.OnlyLeft(available)
}
