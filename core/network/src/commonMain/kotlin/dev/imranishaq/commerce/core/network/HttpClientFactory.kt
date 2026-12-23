package dev.imranishaq.commerce.core.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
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

    fun close() {
        client.close()
    }
}
