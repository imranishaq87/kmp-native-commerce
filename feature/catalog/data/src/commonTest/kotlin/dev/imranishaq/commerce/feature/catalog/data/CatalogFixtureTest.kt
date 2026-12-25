package dev.imranishaq.commerce.feature.catalog.data

import dev.imranishaq.commerce.core.model.StockResult
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.network.PageDto
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogFixtureTest {
    private val products = fixtureProducts.map { assertNotNull(it.toDomain(), it.id) }

    @Test
    fun `every variant is unique and fits its options`() {
        val ids = products.flatMap { product -> product.variants.map { it.id } }
        assertEquals(ids.size, ids.toSet().size)
        products.forEach { product ->
            val combinations = product.options.fold(1) { count, option -> count * option.values.size }
            assertEquals(combinations, product.variants.map { it.values }.toSet().size, product.title)
            product.variants.forEach { variant ->
                variant.values.forEachIndexed { index, value ->
                    assertTrue(value in product.options[index].values)
                }
            }
        }
    }

    @Test
    fun `the listed price is the lowest variant price`() {
        products.forEach { product ->
            assertEquals(product.variants.minOf { it.price.minor }, product.price.minor, product.title)
        }
    }

    @Test
    fun `a product without options has one variant with its own id`() {
        val candle = products.single { it.options.isEmpty() }
        assertEquals(candle.id.value, candle.variants.single().id.value)
        assertEquals("", candle.variants.single().label)
    }

    @Test
    fun `a variant with the wrong number of values is dropped`() {
        val vase = fixtureProducts.first { it.id == "sku-7" }
        val broken = vase.variants.first().copy(values = listOf("Sage"))
        assertEquals(1, vase.copy(variants = listOf(broken, vase.variants.last())).toDomain()?.variants?.size)
        assertNull(vase.copy(variants = listOf(broken)).toDomain())
    }

    @Test
    fun `a variant id finds its product`() = runTest {
        val result = MockCatalogApi().product("sku-11-ink-large")
        assertEquals("sku-11", assertIs<ApiResult.Success<ProductDto>>(result).value.id)
    }

    @Test
    fun `stock is zero for sold out and unknown variants`() = runTest {
        val ids = listOf("sku-11-natural-large", "sku-11-ink-large", "sku-21", "sku-14").map(::VariantId)
        val result = CatalogStockSource(MockCatalogApi()).available(ids.toSet())
        assertEquals(listOf(3, 0, 20, 0), ids.map { assertIs<StockResult.Known>(result).levels[it] })
        val failed = CatalogStockSource(MockCatalogApi(MockScenario.Server)).available(ids.toSet())
        assertIs<StockResult.Failed>(failed)
    }

    @Test
    fun `search finds a product by its color`() = runTest {
        val result = MockCatalogApi().page(1, 20, CatalogFilter(query = "mustard"))
        val page = assertIs<ApiResult.Success<PageDto<ProductDto>>>(result).value
        assertEquals(listOf("sku-10"), page.items.map { it.id })
    }
}
