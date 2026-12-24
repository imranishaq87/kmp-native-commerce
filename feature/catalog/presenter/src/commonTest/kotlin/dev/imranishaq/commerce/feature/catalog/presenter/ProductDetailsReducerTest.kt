package dev.imranishaq.commerce.feature.catalog.presenter

import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.catalog.model.ProductOption
import dev.imranishaq.commerce.feature.catalog.model.ProductVariant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ProductDetailsReducerTest {
    private fun variant(color: String, size: String, minor: Long, inStock: Boolean = true) =
        ProductVariant(VariantId("$color-$size"), listOf(color, size), Money(minor, "USD"), null, color, inStock)

    /** Clay is not made in Tall, and Ink is sold out in Tall. */
    private val vase = Product(
        id = ProductId("vase"),
        title = "Vase",
        description = "",
        price = Money(100, "USD"),
        options = listOf(
            ProductOption("Color", listOf("Sage", "Clay", "Ink")),
            ProductOption("Size", listOf("Small", "Tall")),
        ),
        variants = listOf(
            variant("Sage", "Small", 100),
            variant("Sage", "Tall", 200),
            variant("Clay", "Small", 100),
            variant("Ink", "Small", 100),
            variant("Ink", "Tall", 200, inStock = false),
        ),
    )
    private val loaded = ProductDetailsIntent.Loaded(vase, Freshness.Network)

    private fun open(id: String, vararg intents: ProductDetailsIntent) =
        intents.fold(ProductDetailsState()) { state, intent ->
            productDetailsReducer(ProductId(id)).reduce(state, intent).state
        }

    private fun pick(name: String, value: String) = ProductDetailsIntent.OptionSelected(name, value)

    @Test
    fun `a product opens on its first variant in stock`() {
        assertEquals("Sage-Small", open("vase", loaded).variant?.id?.value)
        val soldOutFirst = vase.copy(variants = vase.variants.reversed())
        val state = open("vase", ProductDetailsIntent.Loaded(soldOutFirst, Freshness.Network))
        assertEquals("Ink-Small", state.variant?.id?.value)
    }

    @Test
    fun `a variant id opens that variant`() {
        assertEquals("Ink-Tall", open("Ink-Tall", loaded).variant?.id?.value)
    }

    @Test
    fun `a choice changes the price and survives a reload`() {
        val state = open("vase", loaded, pick("Size", "Tall"), ProductDetailsIntent.Appear, loaded)
        assertEquals("Sage-Tall", state.variant?.id?.value)
        assertEquals(200, state.variant?.price?.minor)
    }

    @Test
    fun `a combination that is not sold moves to the closest one`() {
        assertEquals("Clay-Small", open("Sage-Tall", loaded, pick("Color", "Clay")).variant?.id?.value)
    }

    @Test
    fun `choices mark what is selected and sold out`() {
        val (color, size) = open("Sage-Tall", loaded).choices
        assertEquals(listOf(true, false, false), color.values.map { it.inStock })
        assertEquals(listOf("Sage", "Clay", "Ink"), color.values.map { it.imageKey })
        assertEquals("Tall", size.selected)
        assertEquals(listOf(null, null), size.values.map { it.imageKey })
    }

    @Test
    fun `only a variant in stock reaches the cart`() {
        val reducer = productDetailsReducer(ProductId("vase"))
        val add = reducer.reduce(open("Sage-Tall", loaded), ProductDetailsIntent.AddToCart).effects.single()
        assertEquals("Sage-Tall", assertIs<ProductDetailsEffect.AddToCart>(add).variant.id.value)
        assertTrue(reducer.reduce(open("Ink-Tall", loaded), ProductDetailsIntent.AddToCart).effects.isEmpty())
    }
}
