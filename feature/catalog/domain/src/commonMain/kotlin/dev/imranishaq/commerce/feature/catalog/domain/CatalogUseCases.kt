package dev.imranishaq.commerce.feature.catalog.domain

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.catalog.api.CatalogRepository

class LoadCatalogPageUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(page: Int, query: String) = repository.page(page, 20, query)
}

class LoadProductUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(id: ProductId) = repository.product(id)
}
