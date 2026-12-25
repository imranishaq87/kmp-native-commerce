package dev.imranishaq.commerce.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import io.ktor.serialization.kotlinx.json.json

class HttpClientHolder {
    val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(CommerceJson)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 10_000
        }
    }

    /** Posts JSON to [url]. The feature modules therefore need no Ktor type. */
    fun jsonPost(url: String, headers: Map<String, String> = emptyMap()) = JsonPost { body ->
        val response = client.post(url) {
            headers.forEach { (name, value) -> header(name, value) }
            setBody(TextContent(body, ContentType.Application.Json))
        }
        JsonResponse(response.status.value, response.bodyAsText())
    }

    fun close() {
        client.close()
    }
}
