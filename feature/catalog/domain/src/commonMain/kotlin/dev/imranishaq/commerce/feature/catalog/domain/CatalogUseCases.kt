package dev.imranishaq.commerce.feature.catalog.domain

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.catalog.api.CatalogRepository
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter

private const val PAGE_SIZE = 8

class LoadCatalogPageUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(page: Int, filter: CatalogFilter) = repository.page(page, PAGE_SIZE, filter)
}

class LoadCategoriesUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke() = repository.categories()
}

class LoadProductUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(id: ProductId) = repository.product(id)
}
