package dev.imranishaq.commerce.feature.cart.presenter

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.cart.domain.AddToCartUseCase
import dev.imranishaq.commerce.feature.cart.domain.ChangeCartQuantityUseCase
import dev.imranishaq.commerce.feature.cart.domain.LoadCartUseCase
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class CartLineState(
    val id: ProductId,
    val title: String,
    val price: Money,
    val quantity: Int,
    val lineTotal: Money,
)

data class CartState(
    val lines: List<CartLineState> = emptyList(),
    val total: Money? = null,
    val phase: ScreenPhase = ScreenPhase.Idle,
)

sealed interface CartIntent {
    data object Appear : CartIntent
    data class Loaded(val cart: Cart) : CartIntent
    data class QuantityChanged(val id: ProductId, val quantity: Int) : CartIntent
    data class Add(val snapshot: CartProductSnapshot) : CartIntent
    data object Checkout : CartIntent
}

sealed interface CartEffect {
    data object OpenCheckout : CartEffect
}

internal sealed interface CartCommand {
    data object Load : CartCommand
    data class SetQuantity(val id: ProductId, val quantity: Int) : CartCommand
    data class Add(val snapshot: CartProductSnapshot) : CartCommand
}

class CartStore(
    loadCart: LoadCartUseCase,
    changeQuantity: ChangeCartQuantityUseCase,
    addToCart: AddToCartUseCase,
) : Store<CartState, CartIntent, CartEffect> {
    private val store = MviStore(
        initialState = CartState(),
        reducer = Reducer<CartState, CartIntent, CartCommand, CartEffect> { state, intent ->
            when (intent) {
                CartIntent.Appear -> ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(CartCommand.Load))
                is CartIntent.Loaded -> ReduceResult(intent.cart.toState())
                is CartIntent.QuantityChanged -> ReduceResult(
                    state,
                    commands = listOf(CartCommand.SetQuantity(intent.id, intent.quantity)),
                )
                is CartIntent.Add -> ReduceResult(state, commands = listOf(CartCommand.Add(intent.snapshot)))
                CartIntent.Checkout -> if (state.lines.isEmpty()) ReduceResult(state)
                else ReduceResult(state, effects = listOf(CartEffect.OpenCheckout))
            }
        },
        commandHandler = { command, dispatch ->
            val cart = when (command) {
                CartCommand.Load -> loadCart()
                is CartCommand.SetQuantity -> changeQuantity(command.id, command.quantity)
                is CartCommand.Add -> addToCart(command.snapshot)
            }
            dispatch(CartIntent.Loaded(cart))
        },
    )

    override val state: StateFlow<CartState> = store.state
    override val effects: Flow<CartEffect> = store.effects
    override fun dispatch(intent: CartIntent) = store.dispatch(intent)
    override fun close() = store.close()
}

private fun Cart.toState(): CartState = CartState(
    lines = lines.map {
        CartLineState(it.snapshot.id, it.snapshot.title, it.snapshot.price, it.quantity, it.lineTotal)
    },
    total = total(),
    phase = if (lines.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
)
