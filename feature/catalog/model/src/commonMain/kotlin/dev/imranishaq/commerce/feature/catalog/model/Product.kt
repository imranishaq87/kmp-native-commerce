package dev.imranishaq.commerce.feature.catalog.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId

data class Product(
    val id: ProductId,
    val title: String,
    val description: String,
    val price: Money,
)
