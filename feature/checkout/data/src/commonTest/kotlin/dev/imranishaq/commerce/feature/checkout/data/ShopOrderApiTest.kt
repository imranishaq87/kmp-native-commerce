package dev.imranishaq.commerce.feature.checkout.data

import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.GraphQlClient
import dev.imranishaq.commerce.core.network.JsonResponse
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ShopOrderApiTest {
    private var sent = ""

    private fun api(id: String, quantity: Int, errors: String = "") = ShopOrderApi(
        GraphQlClient { body ->
            sent = body
            val line = """{"quantity":$quantity,"merchandise":{"id":"gid://shopify/ProductVariant/$id"}}"""
            val cart = """{"cart":{"lines":{"nodes":[$line]}},"userErrors":[$errors]}"""
            JsonResponse(200, """{"data":{"cartCreate":$cart}}""")
        },
    )

    private suspend fun accepted(api: OrderApi) = (api.accepts(mapOf("10-21" to 2)) as ApiResult.Success).value

    @Test
    fun `an order is accepted only when every line comes back in full`() = runTest {
        assertTrue(accepted(api("21", 2)))
        assertTrue("gid://shopify/ProductVariant/21" in sent)
        assertEquals(false, accepted(api("21", 1)))
        assertEquals(false, accepted(api("99", 2)), "the store swapped the item")
        assertEquals(false, accepted(api("21", 2, """{"message":"Not allowed"}""")))
    }
}
