package dev.imranishaq.commerce.feature.catalog.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.database.CatalogProduct
import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.Page
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.StockResult
import dev.imranishaq.commerce.core.model.StockSource
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.model.moneyOrNull
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.CommerceJson
import dev.imranishaq.commerce.core.network.HttpStatusException
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.network.MockScenarioFixture
import dev.imranishaq.commerce.core.network.PageDto
import dev.imranishaq.commerce.core.network.runApiCall
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.feature.catalog.api.CatalogRepository
import dev.imranishaq.commerce.feature.catalog.api.CatalogResult
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.catalog.model.ProductCategory
import dev.imranishaq.commerce.feature.catalog.model.ProductDetails
import dev.imranishaq.commerce.feature.catalog.model.ProductOption
import dev.imranishaq.commerce.feature.catalog.model.ProductVariant
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import org.koin.core.module.Module
import org.koin.dsl.module

@Serializable
internal data class ProductDto(
    val id: String,
    val title: String,
    val description: String,
    val categoryId: String,
    val priceMinor: Long,
    val currency: String,
    val rating: Double,
    val reviewCount: Int,
    val imageKey: String,
    val highlights: List<String> = emptyList(),
    val compareAtMinor: Long? = null,
    val inStock: Boolean = true,
    val featured: Boolean = false,
    val options: List<OptionDto> = emptyList(),
    val variants: List<VariantDto> = emptyList(),
)

@Serializable
internal data class OptionDto(
    val name: String,
    val values: List<String>,
)

@Serializable
internal data class VariantDto(
    val id: String,
    val values: List<String>,
    val priceMinor: Long,
    val imageKey: String,
    val compareAtMinor: Long? = null,
    val inStock: Boolean = true,
)

@Serializable
internal data class StockDto(
    val variantId: String,
    val available: Int,
)

@Serializable
internal data class CategoryDto(
    val id: String,
    val name: String,
)

/** [product] accepts the id of a product or of one of its variants. [stock] answers every id it is given. */
internal interface CatalogApi {
    suspend fun page(page: Int, pageSize: Int, filter: CatalogFilter): ApiResult<PageDto<ProductDto>>

    suspend fun product(id: String): ApiResult<ProductDto>

    suspend fun stock(ids: Set<String>): ApiResult<List<StockDto>>

    suspend fun categories(): ApiResult<List<CategoryDto>>
}

/** Offline fixture with the same operations as the online store. */
internal class MockCatalogApi(
    private val scenario: MockScenario = MockScenario.Success,
) : CatalogApi {
    override suspend fun page(page: Int, pageSize: Int, filter: CatalogFilter): ApiResult<PageDto<ProductDto>> {
        val matches = if (scenario == MockScenario.Empty) emptyList() else fixtureProducts.filter { it.matches(filter) }
        val start = ((page - 1) * pageSize).coerceAtLeast(0)
        val body = PageDto(matches.drop(start).take(pageSize), page, pageSize, matches.size)
        return respond(PageDto.serializer(ProductDto.serializer()), body)
    }

    override suspend fun product(id: String): ApiResult<ProductDto> {
        val match = fixtureProducts.firstOrNull { it.isNamedBy(id) } ?: return ApiResult.Failure(AppError.NotFound)
        return respond(ProductDto.serializer(), match)
    }

    override suspend fun stock(ids: Set<String>): ApiResult<List<StockDto>> =
        respond(ListSerializer(StockDto.serializer()), ids.map { StockDto(it, fixtureStock(it)) })

    override suspend fun categories(): ApiResult<List<CategoryDto>> =
        respond(ListSerializer(CategoryDto.serializer()), fixtureCategories)

    /** Round-trips the body through JSON so the fixture exercises the same decoding as a server. */
    private suspend fun <T> respond(serializer: KSerializer<T>, value: T): ApiResult<T> {
        val body = CommerceJson.encodeToString(serializer, value)
        val fixture = MockScenarioFixture(scenario, body, body, """{"fields":[]}""")
        return runApiCall(retryReads = true) {
            val response = fixture.execute()
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            CommerceJson.decodeFromString(serializer, response.body)
        }
    }
}

private fun ProductDto.matches(filter: CatalogFilter): Boolean {
    val query = filter.query.trim()
    val inCategory = filter.categoryId == null || categoryId == filter.categoryId
    val words = listOf(title, categoryId) + options.flatMap { it.values }
    return inCategory && words.any { it.contains(query, ignoreCase = true) }
}

private fun ProductDto.isNamedBy(id: String): Boolean = this.id == id || variants.any { it.id == id }

internal class CatalogRepositoryImpl(
    private val api: CatalogApi,
    private val database: CommerceDatabase,
    private val clock: EpochClock,
) : CatalogRepository {
    private val queries = database.commerceQueries

    override suspend fun page(page: Int, pageSize: Int, filter: CatalogFilter): CatalogResult<Page<Product>> =
        when (val result = api.page(page, pageSize, filter)) {
            is ApiResult.Success -> {
                val products = result.value.items.mapNotNull { it.toDomain() }
                if (page == 1 && filter.isEmpty) save(result.value.items)
                CatalogResult.Ok(
                    Page(products, result.value.page, result.value.pageSize, result.value.totalCount),
                    Freshness.Network,
                )
            }
            is ApiResult.Failure -> cachedPage(page, pageSize, filter) ?: CatalogResult.Err(result.error)
        }

    override suspend fun product(id: ProductId): CatalogResult<Product> =
        when (val result = api.product(id.value)) {
            is ApiResult.Success -> result.value.toDomain()?.let { CatalogResult.Ok(it, Freshness.Network) }
                ?: CatalogResult.Err(AppError.Unexpected)
            is ApiResult.Failure -> {
                val rows = queries.selectCatalog().executeAsList()
                val row = rows.firstOrNull { it.toDto().isNamedBy(id.value) }
                val cached = row?.toDto()?.toDomain()
                if (cached != null) CatalogResult.Ok(cached, Freshness.Cached(row.savedAtEpochSeconds))
                else CatalogResult.Err(result.error)
            }
        }

    override suspend fun categories(): CatalogResult<List<ProductCategory>> =
        when (val result = api.categories()) {
            is ApiResult.Success ->
                CatalogResult.Ok(result.value.map { ProductCategory(it.id, it.name) }, Freshness.Network)
            is ApiResult.Failure -> CatalogResult.Err(result.error)
        }

    private fun save(products: List<ProductDto>) = database.transaction {
        val now = clock.nowEpochSeconds()
        queries.clearCatalog()
        products.forEachIndexed { index, product -> queries.upsertCatalog(product.toRow(index, now)) }
    }

    private fun cachedPage(page: Int, pageSize: Int, filter: CatalogFilter): CatalogResult<Page<Product>>? {
        if (page != 1 || !filter.isEmpty) return null
        val rows = queries.selectCatalog().executeAsList()
        if (rows.isEmpty()) return null
        val products = rows.mapNotNull { it.toDto().toDomain() }
        return CatalogResult.Ok(
            Page(products, 1, pageSize, products.size),
            Freshness.Cached(rows.first().savedAtEpochSeconds),
        )
    }
}

internal class CatalogStockSource(private val api: CatalogApi) : StockSource {
    override suspend fun available(ids: Set<VariantId>): StockResult =
        when (val result = api.stock(ids.mapTo(mutableSetOf()) { it.value })) {
            is ApiResult.Success -> {
                val levels = result.value.associate { it.variantId to it.available }
                StockResult.Known(ids.associateWith { levels[it.value] ?: 0 })
            }
            is ApiResult.Failure -> StockResult.Failed(result.error)
        }
}

private val optionsSerializer = ListSerializer(OptionDto.serializer())
private val variantsSerializer = ListSerializer(VariantDto.serializer())

/** Returns null when the price or every variant is invalid. */
internal fun ProductDto.toDomain(): Product? {
    val money = moneyOrNull(priceMinor, currency) ?: return null
    val details = ProductDetails(
        categoryId = categoryId,
        compareAtPrice = compareAtMinor?.let { moneyOrNull(it, currency) },
        rating = rating,
        reviewCount = reviewCount,
        imageKey = imageKey,
        highlights = highlights,
        inStock = inStock,
        featured = featured,
    )
    val sold = variants.ifEmpty { listOf(VariantDto(id, emptyList(), priceMinor, imageKey, compareAtMinor, inStock)) }
        .filter { it.values.size == options.size }
        .mapNotNull { it.toDomain(currency) }
        .ifEmpty { return null }
    return Product(
        ProductId(id),
        title,
        description,
        money,
        details,
        options.map { ProductOption(it.name, it.values) },
        sold,
    )
}

private fun VariantDto.toDomain(currency: String): ProductVariant? {
    val money = moneyOrNull(priceMinor, currency) ?: return null
    val compareAt = compareAtMinor?.let { moneyOrNull(it, currency) }
    return ProductVariant(VariantId(id), values, money, compareAt, imageKey, inStock)
}

private fun CatalogProduct.toDto() = ProductDto(
    id = id,
    title = title,
    description = description,
    categoryId = categoryId,
    priceMinor = priceMinor,
    currency = currency,
    rating = rating,
    reviewCount = reviewCount.toInt(),
    imageKey = imageKey,
    highlights = highlights.split('\n').filter { it.isNotEmpty() },
    compareAtMinor = compareAtMinor,
    inStock = inStock == 1L,
    featured = featured == 1L,
    options = CommerceJson.decodeFromString(optionsSerializer, options),
    variants = CommerceJson.decodeFromString(variantsSerializer, variants),
)

private fun ProductDto.toRow(position: Int, savedAt: Long) = CatalogProduct(
    id = id,
    position = position.toLong(),
    title = title,
    description = description,
    categoryId = categoryId,
    priceMinor = priceMinor,
    compareAtMinor = compareAtMinor,
    currency = currency,
    rating = rating,
    reviewCount = reviewCount.toLong(),
    imageKey = imageKey,
    highlights = highlights.joinToString("\n"),
    inStock = if (inStock) 1L else 0L,
    featured = if (featured) 1L else 0L,
    options = CommerceJson.encodeToString(optionsSerializer, options),
    variants = CommerceJson.encodeToString(variantsSerializer, variants),
    savedAtEpochSeconds = savedAt,
)

/** Uses the online store. A [fixture] scenario replaces it with bundled offline data. */
fun catalogDataModule(fixture: MockScenario? = null): Module = module {
    single<CatalogApi> { if (fixture == null) ShopCatalogApi(get()) else MockCatalogApi(fixture) }
    single<CatalogRepository> { CatalogRepositoryImpl(get(), get(), get()) }
    single<StockSource> { CatalogStockSource(get()) }
}
