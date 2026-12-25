package dev.imranishaq.commerce.feature.catalog.data

import kotlinx.serialization.Serializable

/** Shapes of the Shopify Storefront API. Only the fields this app reads are listed. */
@Serializable
internal data class Nodes<T>(
    val nodes: List<T>,
    val pageInfo: PageInfo = PageInfo(),
)

@Serializable
internal data class PageInfo(
    val hasNextPage: Boolean = false,
    val endCursor: String? = null,
)

@Serializable
internal data class ShopProduct(
    val id: String,
    val title: String,
    val description: String,
    val availableForSale: Boolean,
    val featuredImage: ShopImage? = null,
    val collections: Nodes<ShopCollection>,
    val options: List<OptionDto>,
    val variants: Nodes<ShopVariant>,
)

@Serializable
internal data class ShopVariant(
    val id: String,
    val availableForSale: Boolean,
    val price: ShopMoney,
    val compareAtPrice: ShopMoney? = null,
    val selectedOptions: List<ShopSelectedOption>,
    val image: ShopImage? = null,
)

@Serializable
internal data class ShopMoney(
    val amount: String,
    val currencyCode: String,
)

@Serializable
internal data class ShopSelectedOption(
    val name: String,
    val value: String,
)

@Serializable
internal data class ShopImage(val url: String)

@Serializable
internal data class ShopCollection(
    val id: String,
    val handle: String,
    val title: String = "",
)

@Serializable
internal data class ProductsData(val products: Nodes<ShopProduct>)

@Serializable
internal data class SearchData(val search: Nodes<ShopProduct>)

@Serializable
internal data class CollectionData(val collection: ShopCollectionProducts? = null)

@Serializable
internal data class ShopCollectionProducts(
    val id: String,
    val products: Nodes<ShopProduct>,
)

@Serializable
internal data class CollectionsData(val collections: Nodes<ShopCollection>)

@Serializable
internal data class ProductData(val product: ShopProduct? = null)

@Serializable
internal data class ShopStock(
    val id: String,
    val variants: Nodes<ShopVariantStock>,
)

@Serializable
internal data class ShopVariantStock(
    val id: String,
    val availableForSale: Boolean,
    val quantityAvailable: Int? = null,
)
