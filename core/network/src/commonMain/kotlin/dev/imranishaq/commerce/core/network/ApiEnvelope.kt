package dev.imranishaq.commerce.core.network

import kotlinx.serialization.Serializable

/** Shared page envelope. Feature DTOs fill [items]. Pagination is 1-based. A service that gives no total
 * reports one more than it has sent while another page follows. */
@Serializable
data class PageDto<T>(
    val items: List<T>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
)

/** Shared error body. Feature mappers read field codes and do not forward this type to UI. */
@Serializable
data class ApiErrorDto(
    val code: String? = null,
    val fields: List<FieldErrorDto> = emptyList(),
)

@Serializable
data class FieldErrorDto(
    val field: String,
    val code: String,
)
