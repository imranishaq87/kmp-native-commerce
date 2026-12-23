package dev.imranishaq.commerce.core.security

/**
 * Formats a token-store event without the token, password, or authorization header.
 * Callers pass only an event name and whether a token is present.
 */
fun tokenStoreEvent(event: String, tokenPresent: Boolean): String =
    "event=$event tokenPresent=$tokenPresent"
