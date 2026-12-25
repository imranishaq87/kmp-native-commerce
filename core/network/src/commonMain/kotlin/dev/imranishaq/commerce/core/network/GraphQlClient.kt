package dev.imranishaq.commerce.core.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Sends one JSON body. Tests replace it with recorded responses. */
fun interface JsonPost {
    suspend fun send(body: String): JsonResponse
}

data class JsonResponse(
    val status: Int,
    val body: String,
)

/** A GraphQL endpoint. GraphQL reports most failures with status 200, so [call] reads `errors` too. */
class GraphQlClient(private val http: JsonPost) {
    suspend fun <T> query(document: String, variables: JsonObject, data: KSerializer<T>): ApiResult<T> =
        call(document, variables, data, retryReads = true)

    /** Never repeated, because the first attempt may have been applied. */
    suspend fun <T> mutate(document: String, variables: JsonObject, data: KSerializer<T>): ApiResult<T> =
        call(document, variables, data, retryReads = false)

    private suspend fun <T> call(
        document: String,
        variables: JsonObject,
        data: KSerializer<T>,
        retryReads: Boolean,
    ): ApiResult<T> {
        val body = buildJsonObject {
            put("query", JsonPrimitive(document))
            put("variables", variables)
        }.toString()
        return runApiCall(retryReads) {
            val response = http.send(body)
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            val envelope = CommerceJson.parseToJsonElement(response.body).jsonObject
            val error = (envelope["errors"] as? JsonArray)?.firstOrNull()
            if (error != null) throw HttpStatusException(statusOf(error.jsonObject), null)
            CommerceJson.decodeFromJsonElement(data, envelope["data"] ?: JsonNull)
        }
    }

    /** A throttled request is temporary, so it is treated like a 503 and may be retried. */
    private fun statusOf(error: JsonObject): Int {
        val code = (error["extensions"] as? JsonObject)?.get("code")?.jsonPrimitive?.contentOrNull
        return if (code == "THROTTLED") 503 else 500
    }
}
