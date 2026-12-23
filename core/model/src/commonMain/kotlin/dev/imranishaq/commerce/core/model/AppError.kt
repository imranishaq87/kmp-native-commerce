package dev.imranishaq.commerce.core.model

/**
 * Failure a repository surfaces to domain and presentation.
 * UI copy is chosen later from this type. The raw transport body is not included.
 */
sealed interface AppError {
    data object Offline : AppError
    data object Timeout : AppError
    data object Unauthorized : AppError
    data class Validation(val fields: List<FieldError>) : AppError
    data object NotFound : AppError
    data object Unexpected : AppError
}

/** Stable validation identifier. Copy lives in platform string resources. */
data class FieldError(
    val field: String,
    val code: String,
)
