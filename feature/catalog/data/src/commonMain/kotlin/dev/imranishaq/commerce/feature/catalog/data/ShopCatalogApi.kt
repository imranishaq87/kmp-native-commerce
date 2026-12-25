package dev.imranishaq.commerce.feature.catalog.data

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.GraphQlClient
import dev.imranishaq.commerce.core.network.PageDto
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.nullable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Most products one request may return. */
private const val SEARCH_LIMIT = 50

/** Used when an item can be bought but the store does not say how many are left. */
private const val UNCOUNTED_STOCK = 999

private const val PRODUCT_FIELDS = """
fragment ProductFields on Product {
  id title description availableForSale
  featuredImage { url(transform: {maxWidth: 800}) }
  collections(first: 20) { nodes { id handle } }
  options { name values }
  variants(first: 100) { nodes {
    id availableForSale
    price { amount currencyCode } compareAtPrice { amount currencyCode }
    selectedOptions { name value }
    image { url(transform: {maxWidth: 800}) }
  } }
}"""

private const val PRODUCTS = """
query Products(${'$'}first: Int!, ${'$'}after: String) {
  products(first: ${'$'}first, after: ${'$'}after) { pageInfo { hasNextPage endCursor } nodes { ...ProductFields } }
}$PRODUCT_FIELDS"""

private const val COLLECTION = """
query Collection(${'$'}id: ID!, ${'$'}first: Int!, ${'$'}after: String) {
  collection(id: ${'$'}id) { id
    products(first: ${'$'}first, after: ${'$'}after) { pageInfo { hasNextPage endCursor } nodes { ...ProductFields } }
  }
}$PRODUCT_FIELDS"""

private const val SEARCH = """
query Search(${'$'}query: String!, ${'$'}first: Int!, ${'$'}after: String) {
  search(query: ${'$'}query, first: ${'$'}first, after: ${'$'}after, types: [PRODUCT]) {
    pageInfo { hasNextPage endCursor } nodes { ...ProductFields }
  }
}$PRODUCT_FIELDS"""

private const val PRODUCT = """
query Product(${'$'}id: ID!) { product(id: ${'$'}id) { ...ProductFields } }$PRODUCT_FIELDS"""

private const val COLLECTIONS = "{ collections(first: 50) { nodes { id handle title } } }"

/**
 * Reads a store through the Shopify Storefront API. The demo service answers an unknown id with a
 * different product, so every answer is compared with the id that was asked for.
 */
internal class ShopCatalogApi(private val client: GraphQlClient) : CatalogApi {
    /** The store pages by cursor and the app by number. Holds the cursor that starts each known page. */
    private val cursors = MutableStateFlow<Map<Pair<CatalogFilter, Int>, String>>(emptyMap())

    override suspend fun page(page: Int, pageSize: Int, filter: CatalogFilter): ApiResult<PageDto<ProductDto>> {
        val query = filter.query.trim()
        val category = filter.categoryId
        if (query.isNotEmpty() && category != null) return searchIn(category, query)
        val after = cursors.value[filter to page]
        if (page > 1 && after == null) return ApiResult.Failure(AppError.Unexpected)
        val found = when {
            query.isNotEmpty() -> search(query, pageSize, after)
            category != null -> collection(category, pageSize, after)
            else -> client.query(PRODUCTS, paging(pageSize, after), ProductsData.serializer()).map { it.products }
        }
        return found.map { nodes ->
            val next = nodes.pageInfo.endCursor?.takeIf { nodes.pageInfo.hasNextPage }
            if (next != null) cursors.update { it + ((filter to page + 1) to next) }
            val sent = (page - 1) * pageSize + nodes.nodes.size
            val total = if (next == null) sent else page * pageSize + 1
            PageDto(nodes.nodes.mapNotNull { it.toDto() }, page, pageSize, total)
        }
    }

    override suspend fun product(id: String): ApiResult<ProductDto> {
        val wanted = productPart(id) ?: return ApiResult.Failure(AppError.NotFound)
        val variables = buildJsonObject { put("id", "gid://shopify/Product/$wanted") }
        return client.query(PRODUCT, variables, ProductData.serializer()).orNotFound { data ->
            data.product?.takeIf { shortId(it.id) == wanted }?.toDto()
        }
    }

    /** Asks for all products in one request. An id the store does not know has no stock. */
    override suspend fun stock(ids: Set<String>): ApiResult<List<StockDto>> {
        val products = ids.mapNotNull(::productPart).distinct()
        if (products.isEmpty()) return ApiResult.Success(ids.map { StockDto(it, 0) })
        val fields = "{ id variants(first: 100) { nodes { id availableForSale quantityAvailable } } }"
        // Each id holds digits only, so it is safe inside the document.
        val document = products.joinToString("\n", "{", "}") {
            "p$it: product(id: \"gid://shopify/Product/$it\") $fields"
        }
        val serializer = MapSerializer(String.serializer(), ShopStock.serializer().nullable)
        return client.query(document, JsonObject(emptyMap()), serializer).map { answers ->
            val levels = answers.values.filterNotNull().flatMap { product ->
                product.variants.nodes.map { variantId(product.id, it.id) to it.level() }
            }.toMap()
            ids.map { StockDto(it, levels[it] ?: 0) }
        }
    }

    override suspend fun categories(): ApiResult<List<CategoryDto>> =
        client.query(COLLECTIONS, JsonObject(emptyMap()), CollectionsData.serializer()).map { data ->
            data.collections.nodes.filter { it.isCategory }.map { CategoryDto(shortId(it.id), it.title) }
        }

    private suspend fun search(query: String, pageSize: Int, after: String?): ApiResult<Nodes<ShopProduct>> {
        val variables = paging(pageSize, after) { put("query", query) }
        return client.query(SEARCH, variables, SearchData.serializer()).map { it.search }
    }

    private suspend fun collection(id: String, pageSize: Int, after: String?): ApiResult<Nodes<ShopProduct>> {
        val variables = paging(pageSize, after) { put("id", "gid://shopify/Collection/$id") }
        return client.query(COLLECTION, variables, CollectionData.serializer()).orNotFound { data ->
            data.collection?.takeIf { shortId(it.id) == id }?.products
        }
    }

    /** The store cannot search inside a collection, so the best matches are filtered here, on one page. */
    private suspend fun searchIn(category: String, query: String): ApiResult<PageDto<ProductDto>> =
        search(query, SEARCH_LIMIT, after = null).map { found ->
            val items = found.nodes.filter { product -> product.collections.nodes.any { shortId(it.id) == category } }
            PageDto(items.mapNotNull { it.toDto() }, 1, SEARCH_LIMIT, items.size)
        }
}

private fun paging(pageSize: Int, after: String?, more: JsonObjectBuilder.() -> Unit = {}): JsonObject =
    buildJsonObject {
        put("first", pageSize)
        put("after", after)
        more()
    }

/** The product half of a product or variant id. Null when the id cannot belong to the store. */
private fun productPart(id: String): String? =
    id.substringBefore('-').takeIf { part -> part.isNotEmpty() && part.all { it in '0'..'9' } }

private fun ShopVariantStock.level(): Int = when {
    !availableForSale -> 0
    else -> quantityAvailable?.takeIf { it > 0 } ?: UNCOUNTED_STOCK
}

private inline fun <T, R> ApiResult<T>.map(change: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(change(value))
    is ApiResult.Failure -> this
}

private inline fun <T, R : Any> ApiResult<T>.orNotFound(pick: (T) -> R?): ApiResult<R> = when (this) {
    is ApiResult.Success -> pick(value)?.let { ApiResult.Success(it) } ?: ApiResult.Failure(AppError.NotFound)
    is ApiResult.Failure -> this
}
