package dev.imranishaq.commerce.feature.checkout.data

import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.GraphQlClient
import dev.imranishaq.commerce.core.network.HttpStatusException
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.network.MockScenarioFixture
import dev.imranishaq.commerce.core.network.runApiCall
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** Offers the lines to the store before an order is saved. */
internal interface OrderApi {
    /** [quantities] is keyed by variant id. True when the store accepts every line in full. */
    suspend fun accepts(quantities: Map<String, Int>): ApiResult<Boolean>
}

private const val CREATE_CART = """
mutation CreateCart(${'$'}input: CartInput!) {
  cartCreate(input: ${'$'}input) {
    cart { lines(first: 100) { nodes { quantity merchandise { ... on ProductVariant { id } } } } }
    userErrors { message }
  }
}"""

/**
 * Creates a cart in the store. A real store would continue to its own payment page. The demo
 * service has none, so the app stops here. No name, address, or payment data is sent.
 */
internal class ShopOrderApi(private val client: GraphQlClient) : OrderApi {
    override suspend fun accepts(quantities: Map<String, Int>): ApiResult<Boolean> {
        val wanted = quantities.mapKeys { (id, _) -> "gid://shopify/ProductVariant/${id.substringAfter('-')}" }
        val variables = buildJsonObject {
            putJsonObject("input") {
                putJsonArray("lines") {
                    wanted.forEach { (id, quantity) ->
                        addJsonObject {
                            put("merchandiseId", id)
                            put("quantity", quantity)
                        }
                    }
                }
            }
        }
        return when (val result = client.mutate(CREATE_CART, variables, CreateCartData.serializer())) {
            is ApiResult.Failure -> result
            is ApiResult.Success -> {
                val created = result.value.cartCreate
                val lines = created?.cart?.lines?.nodes.orEmpty().associate { it.merchandise.id to it.quantity }
                ApiResult.Success(created?.userErrors?.isEmpty() == true && lines == wanted)
            }
        }
    }
}

/** Offline fixture. It accepts every order in the success scenario. */
internal class FixtureOrderApi(private val scenario: MockScenario) : OrderApi {
    override suspend fun accepts(quantities: Map<String, Int>): ApiResult<Boolean> {
        val fixture = MockScenarioFixture(
            scenario = scenario,
            successBody = """{"ok":true}""",
            emptyBody = """{"ok":true}""",
            validationBody = """{"fields":[{"field":"street","code":"street.tooShort"}]}""",
        )
        return runApiCall(retryReads = false) {
            val response = fixture.execute()
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            true
        }
    }
}

@Serializable
internal data class CreateCartData(val cartCreate: CreatedCart? = null)

@Serializable
internal data class CreatedCart(
    val cart: CartDto? = null,
    val userErrors: List<CartErrorDto> = emptyList(),
)

@Serializable
internal data class CartDto(val lines: CartLinesDto)

@Serializable
internal data class CartLinesDto(val nodes: List<CartLineDto>)

@Serializable
internal data class CartLineDto(
    val quantity: Int,
    val merchandise: MerchandiseDto,
)

@Serializable
internal data class MerchandiseDto(val id: String)

@Serializable
internal data class CartErrorDto(val message: String)
