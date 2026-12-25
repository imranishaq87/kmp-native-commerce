package dev.imranishaq.commerce.core.navigation

import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId

const val APP_SCHEME = "kmpcommerce"
const val APP_LINK_HOST = "commerce.imranishaq.dev"

fun parseDeepLink(raw: String): AppRoute {
    val path = pathOf(raw) ?: return AppRoute.Unrecognized
    val parts = path.trim('/').split('/').filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> AppRoute.CatalogHome
        parts == listOf("cart") -> AppRoute.Cart
        parts.size == 2 && parts[0] == "product" && parts[1].isNotBlank() ->
            AppRoute.Product(ProductId(parts[1]))
        parts.size == 2 && parts[0] == "orders" && parts[1].isNotBlank() ->
            AppRoute.OrderDetails(OrderId(parts[1]))
        else -> AppRoute.Unrecognized
    }
}

private fun pathOf(raw: String): String? {
    val value = raw.trim()
    val schemeSplit = value.split("://", limit = 2)
    if (schemeSplit.size == 2) {
        val scheme = schemeSplit[0].lowercase()
        val rest = schemeSplit[1]
        return when (scheme) {
            APP_SCHEME -> customSchemePath(rest)
            "https", "http" -> {
                val host = rest.substringBefore('/').substringBefore('?')
                if (host != APP_LINK_HOST) null
                else "/" + rest.substringAfter('/', missingDelimiterValue = "").substringBefore('?')
            }
            else -> null
        }
    }
    return if (value.startsWith("/")) value.substringBefore('?') else null
}

private fun customSchemePath(rest: String): String {
    val withoutQuery = rest.substringBefore('?')
    val slash = withoutQuery.indexOf('/')
    if (slash < 0) return if (withoutQuery == "cart") "/cart" else "/"
    val first = withoutQuery.substring(0, slash)
    val path = withoutQuery.substring(slash)
    return if (first == "product" || first == "orders" || first == "cart") "/$withoutQuery" else path
}
