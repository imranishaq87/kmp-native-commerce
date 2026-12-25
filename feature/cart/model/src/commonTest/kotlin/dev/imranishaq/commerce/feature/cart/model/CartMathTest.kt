package dev.imranishaq.commerce.feature.cart.model

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import kotlin.test.Test
import kotlin.test.assertEquals

class CartMathTest {
    private val sage = snapshot("mug-sage", 1999)
    private val clay = snapshot("mug-clay", 500)

    private fun snapshot(variant: String, minor: Long, currency: String = "USD") = CartProductSnapshot(
        ProductId("mug"),
        VariantId(variant),
        "Mug",
        variant.substringAfter('-'),
        Money(minor, currency),
    )

    @Test
    fun `totals use minor units`() {
        assertEquals(2499, Cart(emptyList()).add(sage).add(clay).total()?.minor)
    }

    @Test
    fun `variants of one product are separate lines`() {
        val cart = Cart(emptyList()).add(sage).add(clay).add(sage)
        assertEquals(listOf("sage" to 2, "clay" to 1), cart.lines.map { it.snapshot.variantLabel to it.quantity })
        val stepped = cart.stepQuantity(clay.variantId, 1).changeQuantity(sage.variantId, 0)
        assertEquals(listOf("clay" to 2), stepped.lines.map { it.snapshot.variantLabel to it.quantity })
    }

    @Test
    fun `an item in a new currency replaces lines in the old one`() {
        val cart = Cart(emptyList()).add(sage).add(clay).add(snapshot("mug-ink", 100, "CAD"))
        assertEquals(listOf("ink"), cart.lines.map { it.snapshot.variantLabel })
        assertEquals(Money(100, "CAD"), cart.total())
    }

    @Test
    fun `steps add to the stored quantity and stop at removal`() {
        val id = sage.variantId
        val cart = Cart(emptyList()).add(sage)
        assertEquals(3, cart.stepQuantity(id, 1).stepQuantity(id, 1).itemCount)
        assertEquals(0, cart.stepQuantity(id, -1).lines.size)
        assertEquals(cart, cart.stepQuantity(VariantId("missing"), 1))
    }

    @Test
    fun `quantity zero removes the line`() {
        assertEquals(0, Cart(emptyList()).add(sage).changeQuantity(sage.variantId, 0).lines.size)
    }
}
