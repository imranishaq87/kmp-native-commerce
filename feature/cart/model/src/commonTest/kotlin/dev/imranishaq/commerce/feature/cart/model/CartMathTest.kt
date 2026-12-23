package dev.imranishaq.commerce.feature.cart.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CartMathTest {
    @Test
    fun `totals use minor units`() {
        val cart = Cart(emptyList())
            .add(CartProductSnapshot(ProductId("a"), "A", Money(1999, "USD")))
            .add(CartProductSnapshot(ProductId("b"), "B", Money(500, "USD")))
        assertEquals(2499, cart.total()?.minor)
    }

    @Test
    fun `mixed currencies leave the cart unchanged`() {
        val cart = Cart(emptyList()).add(CartProductSnapshot(ProductId("a"), "A", Money(100, "USD")))
        assertFailsWith<IllegalArgumentException> {
            cart.add(CartProductSnapshot(ProductId("b"), "B", Money(100, "EUR")))
        }
        assertEquals(1, cart.lines.size)
    }

    @Test
    fun `quantity zero removes the line`() {
        val cart = Cart(emptyList())
            .add(CartProductSnapshot(ProductId("a"), "A", Money(100, "USD")))
            .changeQuantity(ProductId("a"), 0)
        assertEquals(0, cart.lines.size)
    }
}
