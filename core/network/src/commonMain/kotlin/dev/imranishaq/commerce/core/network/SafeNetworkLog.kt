package dev.imranishaq.commerce.core.network

/** Formats a network event without tokens, credentials, or authorization headers. */
fun networkEvent(event: String, status: Int? = null): String =
    if (status == null) "event=$event" else "event=$event status=$status"

fun redactHeader(name: String, value: String): String {
    val sensitive = name.equals("Authorization", ignoreCase = true) ||
        name.equals("Cookie", ignoreCase = true)
    return if (sensitive) "$name=<redacted>" else "$name=$value"
}
