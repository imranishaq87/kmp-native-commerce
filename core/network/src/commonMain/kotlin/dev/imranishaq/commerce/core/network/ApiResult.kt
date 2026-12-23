package dev.imranishaq.commerce.core.network

import dev.imranishaq.commerce.core.model.AppError

/**
 * Repository-facing transport result. Feature `:data` maps [Success.value] to a domain
 * type before returning. Presentation never sees this type or a DTO.
 */
sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>

    data class Failure(val error: AppError) : ApiResult<Nothing>
}
