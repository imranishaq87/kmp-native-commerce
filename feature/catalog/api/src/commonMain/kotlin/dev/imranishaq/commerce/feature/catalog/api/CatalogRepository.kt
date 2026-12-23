package dev.imranishaq.commerce.feature.catalog.api

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.Page
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.catalog.model.Product

sealed interface CatalogResult<out T> {
    data class Ok<T>(val value: T, val freshness: Freshness) : CatalogResult<T>
    data class Err(val error: AppError) : CatalogResult<Nothing>
}

interface CatalogRepository {
    suspend fun page(page: Int, pageSize: Int, query: String): CatalogResult<Page<Product>>

    suspend fun product(id: ProductId): CatalogResult<Product>
}
