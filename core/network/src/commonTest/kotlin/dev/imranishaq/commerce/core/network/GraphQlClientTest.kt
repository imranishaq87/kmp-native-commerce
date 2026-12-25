package dev.imranishaq.commerce.core.network

import dev.imranishaq.commerce.core.model.AppError
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals

class GraphQlClientTest {
    private val data = MapSerializer(String.serializer(), String.serializer())
    private val none = JsonObject(emptyMap())
    private var calls = 0

    private fun client(vararg responses: JsonResponse) =
        GraphQlClient { responses[calls++.coerceAtMost(responses.lastIndex)] }

    @Test
    fun `an error inside a successful response is a failure`() = runTest {
        val client = client(JsonResponse(200, """{"errors":[{"message":"No field"}]}"""))
        assertEquals(ApiResult.Failure(AppError.Unexpected), client.query("{a}", none, data))
        assertEquals(1, calls)
    }

    @Test
    fun `a throttled read is retried`() = runTest {
        val throttled = JsonResponse(200, """{"errors":[{"message":"","extensions":{"code":"THROTTLED"}}]}""")
        val client = client(throttled, JsonResponse(200, """{"data":{"a":"b"},"extensions":{}}"""))
        assertEquals(ApiResult.Success(mapOf("a" to "b")), client.query("{a}", none, data))
        assertEquals(2, calls)
    }

    @Test
    fun `a change is sent once`() = runTest {
        val client = client(JsonResponse(503, ""))
        assertEquals(ApiResult.Failure(AppError.Unexpected), client.mutate("{a}", none, data))
        assertEquals(1, calls)
    }
}
