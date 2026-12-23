package dev.imranishaq.commerce.core.network

import kotlinx.serialization.json.Json

/** Shared JSON conventions. Unknown keys are ignored. Missing required keys fail decoding. */
val CommerceJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = false
    explicitNulls = false
}
