package dev.imranishaq.commerce.feature.cart.presenter

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.mvi.KeyedCommand
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.cart.domain.AddToCartUseCase
import dev.imranishaq.commerce.feature.cart.domain.ChangeCartQuantityUseCase
import dev.imranishaq.commerce.feature.cart.domain.ObserveCartUseCase
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class CartLineState(
    val productId: ProductId,
    val variantId: VariantId,
    val title: String,
    val variantLabel: String,
    val quantity: Int,
    val lineTotal: Money,
    val imageKey: String,
)

data class CartState(
    val lines: List<CartLineState> = emptyList(),
    val total: Money? = null,
    val itemCount: Int = 0,
    val phase: ScreenPhase = ScreenPhase.Idle,
)

sealed interface CartIntent {
    data object Appear : CartIntent
    data class Loaded(val cart: Cart) : CartIntent
    data class QuantityStepped(val id: VariantId, val delta: Int) : CartIntent
    data class Remove(val id: VariantId) : CartIntent
    data class Add(val snapshot: CartProductSnapshot) : CartIntent
    data object Checkout : CartIntent
}

sealed interface CartEffect {
    data object OpenCheckout : CartEffect
}

internal sealed interface CartCommand {
    data object Observe : CartCommand, KeyedCommand {
        override val operationKey: String = "cart.observe"
    }
    data class StepQuantity(val id: VariantId, val delta: Int) : CartCommand
    data class Remove(val id: VariantId) : CartCommand
    data class Add(val snapshot: CartProductSnapshot) : CartCommand
}

class CartStore(
    observeCart: ObserveCartUseCase,
    changeQuantity: ChangeCartQuantityUseCase,
    addToCart: AddToCartUseCase,
) : Store<CartState, CartIntent, CartEffect> {
    private val store = MviStore(
        initialState = CartState(),
        reducer = Reducer<CartState, CartIntent, CartCommand, CartEffect> { state, intent ->
            when (intent) {
                CartIntent.Appear -> ReduceResult(
                    if (state.phase == ScreenPhase.Idle) state.copy(phase = ScreenPhase.Loading) else state,
                    commands = listOf(CartCommand.Observe),
                )
                is CartIntent.Loaded -> ReduceResult(intent.cart.toState())
                is CartIntent.QuantityStepped -> ReduceResult(
                    state,
                    commands = listOf(CartCommand.StepQuantity(intent.id, intent.delta)),
                )
                is CartIntent.Remove -> ReduceResult(state, commands = listOf(CartCommand.Remove(intent.id)))
                is CartIntent.Add -> ReduceResult(state, commands = listOf(CartCommand.Add(intent.snapshot)))
                CartIntent.Checkout -> if (state.lines.isEmpty()) ReduceResult(state)
                else ReduceResult(state, effects = listOf(CartEffect.OpenCheckout))
            }
        },
        commandHandler = { command, dispatch ->
            when (command) {
                CartCommand.Observe -> observeCart().collect { dispatch(CartIntent.Loaded(it)) }
                is CartCommand.StepQuantity -> changeQuantity(command.id, command.delta)
                is CartCommand.Remove -> changeQuantity.remove(command.id)
                is CartCommand.Add -> addToCart(command.snapshot)
            }
        },
    )

    override val state: StateFlow<CartState> = store.state
    override val effects: Flow<CartEffect> = store.effects
    override fun dispatch(intent: CartIntent) = store.dispatch(intent)
    override fun close() = store.close()
}

private fun Cart.toState(): CartState = CartState(
    lines = lines.map {
        CartLineState(
            productId = it.snapshot.id,
            variantId = it.snapshot.variantId,
            title = it.snapshot.title,
            variantLabel = it.snapshot.variantLabel,
            quantity = it.quantity,
            lineTotal = it.lineTotal,
            imageKey = it.snapshot.imageKey,
        )
    },
    total = total(),
    itemCount = itemCount,
    phase = if (lines.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
)
