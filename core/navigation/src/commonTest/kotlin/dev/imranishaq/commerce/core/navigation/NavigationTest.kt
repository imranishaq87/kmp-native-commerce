package dev.imranishaq.commerce.core.navigation

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.security.SessionState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class NavigationTest {
    @Test
    fun `product path returns typed product route`() {
        val route = parseDeepLink("kmpcommerce://app/product/sku-1")
        assertEquals(AppRoute.Product(ProductId("sku-1")), route)
        assertEquals(AppRoute.Product(ProductId("sku-1")), parseDeepLink("https://commerce.imranishaq.dev/product/sku-1"))
    }

    @Test
    fun `unknown path is unrecognized`() {
        assertEquals(AppRoute.Unrecognized, parseDeepLink("kmpcommerce://app/unknown"))
        assertEquals(AppRoute.Unrecognized, parseDeepLink("https://example.com/product/sku-1"))
    }

    @Test
    fun `anonymous protected route redirects and keeps pending`() {
        val decision = guard(AppRoute.Product(ProductId("sku-1")), SessionState.Anonymous)
        val redirect = assertIs<GuardDecision.RedirectToLogin>(decision)
        assertEquals(AppRoute.Product(ProductId("sku-1")), redirect.pending)
        val pending = PendingRoute()
        pending.remember(redirect.pending)
        assertEquals(redirect.pending, pending.consume())
        assertEquals(null, pending.consume())
    }

    @Test
    fun `restoring session keeps a protected route pending`() {
        val decision = guard(AppRoute.Cart, SessionState.Restoring)
        val redirect = assertIs<GuardDecision.RedirectToLogin>(decision)
        assertEquals(AppRoute.Cart, redirect.pending)
    }

    @Test
    fun `authenticated session opens protected route`() {
        val decision = guard(AppRoute.Cart, SessionState.Authenticated(100))
        assertEquals(GuardDecision.Open(AppRoute.Cart), decision)
    }

    @Test
    fun `a link that arrives while the shell is open is delivered each time`() = runTest {
        val pending = PendingRoute()
        repeat(2) {
            pending.remember(AppRoute.Cart)
            assertEquals(AppRoute.Cart, pending.routes.first())
            pending.consume()
        }
        assertEquals(null, pending.consume())
    }

    @Test
    fun cartOpensFromTheCustomScheme() {
        assertEquals(AppRoute.Cart, parseDeepLink("kmpcommerce://cart"))
        assertEquals(AppRoute.Cart, parseDeepLink("kmpcommerce://cart/"))
    }
}
