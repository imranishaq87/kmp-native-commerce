package dev.imranishaq.commerce.feature.catalog.data

private const val FEATURED_HANDLE = "featured"

/** Shopify gives a product without choices one option named "Title" with this value. */
private const val NO_CHOICE = "Default Title"

internal val ShopCollection.isCategory: Boolean get() = handle != FEATURED_HANDLE

/** "gid://shopify/Product/42" becomes "42", which is safe in a link and in the database. */
internal fun shortId(gid: String): String = gid.substringAfterLast('/').substringBefore('?')

/** Holds both ids, because the store can look up a product but not a variant alone. */
internal fun variantId(productGid: String, variantGid: String): String = "${shortId(productGid)}-${shortId(variantGid)}"

/** Returns null when no variant has a usable price. */
internal fun ShopProduct.toDto(): ProductDto? {
    val choices = options.filterNot { it.values == listOf(NO_CHOICE) }
    val sold = variants.nodes.mapNotNull { it.toDto(this, choices) }
    val cheapest = sold.minByOrNull { it.priceMinor } ?: return null
    return ProductDto(
        id = shortId(id),
        title = title,
        description = description,
        categoryId = collections.nodes.firstOrNull { it.isCategory }?.let { shortId(it.id) }.orEmpty(),
        priceMinor = cheapest.priceMinor,
        currency = variants.nodes.first().price.currencyCode,
        rating = 0.0,
        reviewCount = 0,
        imageKey = featuredImage?.url ?: cheapest.imageKey,
        compareAtMinor = cheapest.compareAtMinor,
        inStock = availableForSale,
        featured = collections.nodes.any { it.handle == FEATURED_HANDLE },
        // The store can list values that no variant has. They could never be chosen.
        options = choices.mapIndexed { index, option ->
            option.copy(values = option.values.filter { value -> sold.any { it.values[index] == value } })
        },
        variants = sold,
    )
}

private fun ShopVariant.toDto(product: ShopProduct, choices: List<OptionDto>): VariantDto? {
    val minor = minorUnits(price.amount) ?: return null
    val values = choices.map { choice -> selectedOptions.firstOrNull { it.name == choice.name }?.value ?: return null }
    return VariantDto(
        id = variantId(product.id, id),
        values = values,
        priceMinor = minor,
        imageKey = (image ?: product.featuredImage)?.url.orEmpty(),
        compareAtMinor = compareAtPrice?.let { minorUnits(it.amount) }?.takeIf { it > minor },
        inStock = availableForSale,
    )
}

/** Reads "25.0" as 2500 without a floating-point step. Every supported currency has two decimals. */
internal fun minorUnits(amount: String): Long? {
    val whole = amount.substringBefore('.').toLongOrNull()?.takeIf { it >= 0 } ?: return null
    val decimals = amount.substringAfter('.', "").padEnd(2, '0')
    if (decimals.drop(2).any { it != '0' }) return null
    return decimals.take(2).toIntOrNull()?.let { whole * 100 + it }
}
