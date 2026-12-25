package dev.imranishaq.commerce.feature.catalog.data

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.GraphQlClient
import dev.imranishaq.commerce.core.network.JsonResponse
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Bodies follow responses recorded from the demo store. */
class ShopCatalogApiTest {
    private val sent = mutableListOf<String>()

    private fun api(vararg data: String) = ShopCatalogApi(
        GraphQlClient { body ->
            sent += body
            JsonResponse(200, """{"data":${data[sent.lastIndex.coerceAtMost(data.lastIndex)]}}""")
        },
    )

    private fun variant(id: Int, amount: String, vararg options: Pair<String, String>): String {
        val selected = options.joinToString { (name, value) -> """{"name":"$name","value":"$value"}""" }
        return """{"id":"gid://shopify/ProductVariant/$id","availableForSale":${id != 23},"quantityAvailable":4,
            "price":{"amount":"$amount","currencyCode":"CAD"},"selectedOptions":[$selected],
            "image":{"url":"https://cdn.example/$id.jpg"}}"""
    }

    private fun product(id: Int, options: String, vararg variants: String) =
        """{"id":"gid://shopify/Product/$id","title":"Hoodie","description":"Warm","availableForSale":true,
            "featuredImage":{"url":"https://cdn.example/$id.jpg"},"options":[$options],
            "collections":{"nodes":[{"id":"gid://shopify/Collection/7","handle":"featured"},
            {"id":"gid://shopify/Collection/8","handle":"tops"}]},"variants":{"nodes":[${variants.joinToString()}]}}"""

    private val hoodie = product(
        10,
        """{"name":"Color","values":["Red","Clay"]},{"name":"Size","values":["Small","Large"]}""",
        variant(21, "90.5", "Size" to "Large", "Color" to "Red"),
        variant(22, "80.0", "Size" to "Small", "Color" to "Red"),
    )

    private val hat = product(
        11,
        """{"name":"Title","values":["Default Title"]}""",
        variant(31, "5", "Title" to "Default Title"),
    )

    private fun products(next: Boolean, vararg items: String) =
        """{"products":{"pageInfo":{"hasNextPage":$next,"endCursor":"end"},"nodes":[${items.joinToString()}]}}"""

    private fun <T> value(result: ApiResult<T>): T = assertIs<ApiResult.Success<T>>(result).value

    @Test
    fun `a store product keeps only choices that can be bought`() = runTest {
        val dto = value(api("""{"product":$hoodie}""").product("10-22"))
        assertEquals(listOf(listOf("Red"), listOf("Small", "Large")), dto.options.map { it.values })
        val loaded = assertNotNull(dto.toDomain())
        val labels = loaded.variants.map { it.id.value to it.label }
        assertEquals(listOf("10-21" to "Red · Large", "10-22" to "Red · Small"), labels)
        assertEquals(8000, loaded.price.minor)
        assertEquals("CAD", loaded.price.currency)
        assertEquals("8", loaded.details.categoryId)
        assertTrue(loaded.details.featured)
    }

    @Test
    fun `a product without choices has one unlabelled variant`() = runTest {
        val loaded = value(api("""{"product":$hat}""").product("11")).toDomain()
        assertEquals(emptyList(), loaded?.options)
        assertEquals("11-31" to "", loaded?.variants?.single()?.let { it.id.value to it.label })
    }

    @Test
    fun `another product in place of an unknown one is not found`() = runTest {
        assertEquals(ApiResult.Failure(AppError.NotFound), api("""{"product":$hoodie}""").product("99"))
        assertEquals(ApiResult.Failure(AppError.NotFound), api("""{"product":null}""").product("10"))
        val before = sent.size
        assertEquals(ApiResult.Failure(AppError.NotFound), api().product("sku-11"))
        assertEquals(before, sent.size)
    }

    @Test
    fun `the next page continues from the last cursor`() = runTest {
        val api = api(products(true, hoodie), products(false, hat))
        val first = value(api.page(1, 1, CatalogFilter()))
        assertTrue(first.page * first.pageSize < first.totalCount)
        val second = value(api.page(2, 1, CatalogFilter()))
        assertEquals(2, second.totalCount)
        assertEquals(listOf("11"), second.items.map { it.id })
        assertTrue("\"after\":\"end\"" in sent.last())
    }

    @Test
    fun `a search inside a category drops other categories`() = runTest {
        val found = """{"search":{"nodes":[$hoodie]}}"""
        assertEquals(1, value(api(found).page(1, 8, CatalogFilter("hood", "8"))).items.size)
        assertEquals(0, value(api(found).page(1, 8, CatalogFilter("hood", "5"))).items.size)
    }

    @Test
    fun `stock is zero for sold out and replaced and foreign ids`() = runTest {
        val answers = """{"p10":${product(10, "", variant(21, "1"), variant(23, "1"))},"p99":$hat}"""
        val ids = setOf("10-21", "10-23", "99-31", "sku-4-forest")
        val levels = value(api(answers).stock(ids)).associate { it.variantId to it.available }
        assertEquals(mapOf("10-21" to 4, "10-23" to 0, "99-31" to 0, "sku-4-forest" to 0), levels)
    }

    @Test
    fun `amounts are read without rounding`() {
        assertEquals(listOf(2500L, 1999L, 500L), listOf("25.0", "19.99", "5").map(::minorUnits))
        assertNull(minorUnits("1.005"))
        assertNull(minorUnits("-1.0"))
    }
}
