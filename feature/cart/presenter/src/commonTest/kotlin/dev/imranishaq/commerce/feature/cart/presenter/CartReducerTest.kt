package dev.imranishaq.commerce.feature.cart.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.StockProblem
import dev.imranishaq.commerce.core.model.StockResult
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartLine
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CartReducerTest {
    private val mug = VariantId("mug-sage")

    private fun loaded(quantity: Int) = CartIntent.Loaded(
        Cart(listOf(CartLine(CartProductSnapshot(ProductId("mug"), mug, "Mug", "Sage", Money(100, "USD")), quantity))),
    )

    private fun level(available: Int) = StockResult.Known(mapOf(mug to available))

    private fun after(vararg intents: CartIntent) =
        intents.fold(CartState()) { state, intent -> cartReducer.reduce(state, intent).state }

    private fun problem(state: CartState) = state.lines.single().stockProblem

    @Test
    fun `stock is loaded for a new line and again when the cart reappears`() {
        val first = cartReducer.reduce(CartState(), loaded(1))
        assertEquals(listOf<CartCommand>(CartCommand.LoadStock(setOf(mug))), first.commands)
        val known = after(loaded(1), CartIntent.StockLoaded(level(5)))
        assertTrue(cartReducer.reduce(known, loaded(2)).commands.isEmpty())
        val again = cartReducer.reduce(known, CartIntent.Appear).commands
        assertEquals(listOf(CartCommand.Observe, CartCommand.LoadStock(setOf(mug))), again)
    }

    @Test
    fun `a line above stock blocks checkout until it is reduced`() {
        val short = after(loaded(3), CartIntent.StockLoaded(level(2)))
        assertEquals(StockProblem.OnlyLeft(2), problem(short))
        assertTrue(cartReducer.reduce(short, CartIntent.Checkout).commands.isEmpty())
        val reduced = cartReducer.reduce(short, loaded(2)).state
        assertEquals(null, problem(reduced))
        assertTrue(reduced.canCheckOut)
    }

    @Test
    fun `checkout opens only after stock is checked again`() {
        val ready = after(loaded(1), CartIntent.StockLoaded(level(5)))
        val checking = cartReducer.reduce(ready, CartIntent.Checkout)
        assertTrue(checking.effects.isEmpty())
        assertTrue(cartReducer.reduce(checking.state, CartIntent.Checkout).commands.isEmpty())
        val open = cartReducer.reduce(checking.state, CartIntent.CheckoutChecked(level(1)))
        assertEquals(listOf<CartEffect>(CartEffect.OpenCheckout), open.effects)
        assertFalse(open.state.isCheckingStock)
    }

    @Test
    fun `an item that sold out meanwhile keeps the shopper in the cart`() {
        val checking = after(loaded(1), CartIntent.StockLoaded(level(5)), CartIntent.Checkout)
        val result = cartReducer.reduce(checking, CartIntent.CheckoutChecked(level(0)))
        assertEquals(StockProblem.SoldOut, problem(result.state))
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun `a failed check leaves the decision to order placement`() {
        val failed = CartIntent.CheckoutChecked(StockResult.Failed(AppError.Offline))
        assertEquals(1, cartReducer.reduce(after(loaded(1), CartIntent.Checkout), failed).effects.size)
    }
}
