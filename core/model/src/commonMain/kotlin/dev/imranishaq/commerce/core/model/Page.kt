package dev.imranishaq.commerce.core.model

import kotlin.jvm.JvmInline

data class Page<T>(
    val items: List<T>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
) {
    val hasMore: Boolean get() = page * pageSize < totalCount
}

sealed interface Freshness {
    data object Network : Freshness

    data class Cached(val savedAtEpochSeconds: Long) : Freshness
}

@JvmInline
value class Quantity(val value: Int) {
    init {
        require(value > 0) { "Quantity must be positive" }
    }
}
