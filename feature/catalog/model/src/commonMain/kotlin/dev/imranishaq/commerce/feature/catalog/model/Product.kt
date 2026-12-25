package dev.imranishaq.commerce.feature.catalog.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId

/**
 * [price] is the lowest variant price, for lists. A loaded product always has a variant. A product
 * with nothing to choose has one variant and no [options].
 */
data class Product(
    val id: ProductId,
    val title: String,
    val description: String,
    val price: Money,
    val details: ProductDetails = ProductDetails(),
    val options: List<ProductOption> = emptyList(),
    val variants: List<ProductVariant> = emptyList(),
)

/** Merchandising fields. [imageKey] is an https address, or the name of an image bundled in both apps. */
data class ProductDetails(
    val categoryId: String = "",
    val compareAtPrice: Money? = null,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val imageKey: String = "",
    val highlights: List<String> = emptyList(),
    val inStock: Boolean = true,
    val featured: Boolean = false,
)

/** One choice, such as color. [values] are in display order. */
data class ProductOption(
    val name: String,
    val values: List<String>,
)

/** [values] holds one value for each entry of [Product.options], in the same order. */
data class ProductVariant(
    val id: VariantId,
    val values: List<String>,
    val price: Money,
    val compareAtPrice: Money? = null,
    val imageKey: String = "",
    val inStock: Boolean = true,
) {
    /** Text shown beside the title in a cart or an order. Empty when there was nothing to choose. */
    val label: String get() = values.joinToString(" · ")
}

/** Whole percent off [Product.price], or null when the product is not reduced. */
val Product.discountPercent: Int? get() = percentOff(price, details.compareAtPrice)

val ProductVariant.discountPercent: Int? get() = percentOff(price, compareAtPrice)

/** True when another variant costs more, so a list shows the price as a starting price. */
val Product.hasPriceRange: Boolean get() = variants.any { it.price != price }

private fun percentOff(price: Money, compareAt: Money?): Int? {
    val before = compareAt?.takeIf { it.currency == price.currency } ?: return null
    if (before.minor <= price.minor) return null
    return ((before.minor - price.minor) * 100 / before.minor).toInt()
}

data class ProductCategory(
    val id: String,
    val name: String,
)

data class CatalogFilter(
    val query: String = "",
    val categoryId: String? = null,
) {
    val isEmpty: Boolean get() = query.isBlank() && categoryId == null
}
