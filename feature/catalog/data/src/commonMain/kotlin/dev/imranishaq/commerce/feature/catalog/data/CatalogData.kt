package dev.imranishaq.commerce.feature.catalog.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.Page
import dev.imranishaq.commerce.core.model.ProductId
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
import dev.imranishaq.commerce.feature.catalog.model.Product
import kotlinx.serialization.Serializable
import org.koin.core.module.Module
import org.koin.dsl.module

@Serializable
internal data class ProductDto(
    val id: String,
    val title: String,
    val description: String,
    val priceMinor: Long,
    val currency: String,
)

internal class MockCatalogApi(
    private val scenario: MockScenario = MockScenario.Success,
) {
    private val products = (1..24).map { index ->
        ProductDto(
            id = "sku-$index",
            title = "Product $index",
            description = "Fixture product $index for the mock catalog.",
            priceMinor = 1000L + index * 50,
            currency = "USD",
        )
    }

    suspend fun page(page: Int, pageSize: Int, query: String): ApiResult<PageDto<ProductDto>> {
        val filtered = products.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
        val body = if (scenario == MockScenario.Empty) {
            """{"items":[],"page":$page,"pageSize":$pageSize,"totalCount":0}"""
        } else {
            val start = ((page - 1) * pageSize).coerceAtLeast(0)
            val items = filtered.drop(start).take(pageSize)
            CommerceJson.encodeToString(
                PageDto.serializer(ProductDto.serializer()),
                PageDto(items, page, pageSize, filtered.size),
            )
        }
        return decodePage(execute(body))
    }

    suspend fun product(id: String): ApiResult<ProductDto> {
        val match = products.firstOrNull { it.id == id }
        val body = match?.let { CommerceJson.encodeToString(ProductDto.serializer(), it) } ?: """{"code":"missing"}"""
        val statusScenario = if (match == null) MockScenario.Server else scenario
        return when (val raw = execute(body, statusScenario, missing = match == null)) {
            is ApiResult.Failure -> raw
            is ApiResult.Success -> try {
                ApiResult.Success(CommerceJson.decodeFromString(ProductDto.serializer(), raw.value))
            } catch (_: Exception) {
                ApiResult.Failure(AppError.Unexpected)
            }
        }
    }

    private suspend fun execute(
        successBody: String,
        chosen: MockScenario = scenario,
        missing: Boolean = false,
    ): ApiResult<String> {
        if (missing) return ApiResult.Failure(AppError.NotFound)
        val fixture = MockScenarioFixture(chosen, successBody, successBody, """{"fields":[]}""")
        return runApiCall(retryReads = true) {
            val response = fixture.execute()
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            response.body
        }
    }

    private fun decodePage(result: ApiResult<String>): ApiResult<PageDto<ProductDto>> = when (result) {
        is ApiResult.Failure -> result
        is ApiResult.Success -> try {
            ApiResult.Success(CommerceJson.decodeFromString(PageDto.serializer(ProductDto.serializer()), result.value))
        } catch (_: Exception) {
            ApiResult.Failure(AppError.Unexpected)
        }
    }
}

internal class CatalogRepositoryImpl(
    private val api: MockCatalogApi,
    private val database: CommerceDatabase,
    private val clock: EpochClock,
) : CatalogRepository {
    override suspend fun page(page: Int, pageSize: Int, query: String): CatalogResult<Page<Product>> {
        return when (val result = api.page(page, pageSize, query)) {
            is ApiResult.Success -> {
                val products = result.value.items.mapNotNull { it.toDomain() }
                if (page == 1 && query.isBlank()) {
                    database.commerceQueries.clearCatalog()
                    val now = clock.nowEpochSeconds()
                    products.forEach { product ->
                        database.commerceQueries.upsertCatalog(
                            product.id.value,
                            product.title,
                            product.description,
                            product.price.minor,
                            product.price.currency,
                            now,
                        )
                    }
                }
                CatalogResult.Ok(
                    Page(products, result.value.page, result.value.pageSize, result.value.totalCount),
                    Freshness.Network,
                )
            }
            is ApiResult.Failure -> cachedPage(page, pageSize, query) ?: CatalogResult.Err(result.error)
        }
    }

    override suspend fun product(id: ProductId): CatalogResult<Product> {
        return when (val result = api.product(id.value)) {
            is ApiResult.Success -> result.value.toDomain()?.let { CatalogResult.Ok(it, Freshness.Network) }
                ?: CatalogResult.Err(AppError.Unexpected)
            is ApiResult.Failure -> {
                val cached = database.commerceQueries.selectCatalog().executeAsList()
                    .firstOrNull { it.id == id.value }
                    ?.toDomain()
                if (cached != null) CatalogResult.Ok(cached, Freshness.Cached(clock.nowEpochSeconds()))
                else CatalogResult.Err(result.error)
            }
        }
    }

    private fun cachedPage(page: Int, pageSize: Int, query: String): CatalogResult<Page<Product>>? {
        if (page != 1 || query.isNotBlank()) return null
        val rows = database.commerceQueries.selectCatalog().executeAsList()
        if (rows.isEmpty()) return null
        val products = rows.mapNotNull { it.toDomain() }
        val savedAt = rows.first().savedAtEpochSeconds
        return CatalogResult.Ok(Page(products, 1, pageSize, products.size), Freshness.Cached(savedAt))
    }
}

private fun ProductDto.toDomain(): Product? {
    val money = moneyOrNull(priceMinor, currency) ?: return null
    return Product(ProductId(id), title, description, money)
}

private fun dev.imranishaq.commerce.core.database.CatalogProduct.toDomain(): Product? {
    val money = moneyOrNull(priceMinor, currency) ?: return null
    return Product(ProductId(id), title, description, money)
}

fun catalogDataModule(scenario: MockScenario = MockScenario.Success): Module = module {
    single<CatalogRepository> {
        CatalogRepositoryImpl(MockCatalogApi(scenario), get(), get<dev.imranishaq.commerce.core.security.EpochClock>())
    }
}
