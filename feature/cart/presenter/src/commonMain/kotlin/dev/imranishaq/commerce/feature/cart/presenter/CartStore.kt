package dev.imranishaq.commerce.feature.cart.presenter

import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.StockProblem
import dev.imranishaq.commerce.core.model.StockResult
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.model.stockProblem
import dev.imranishaq.commerce.core.mvi.KeyedCommand
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.cart.domain.AddToCartUseCase
import dev.imranishaq.commerce.feature.cart.domain.ChangeCartQuantityUseCase
import dev.imranishaq.commerce.feature.cart.domain.CheckStockUseCase
import dev.imranishaq.commerce.feature.cart.domain.ObserveCartUseCase
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class CartLineState(
    val variantId: VariantId,
    val title: String,
    val variantLabel: String,
    val quantity: Int,
    val lineTotal: Money,
    val imageKey: String,
    val stockProblem: StockProblem? = null,
)

/** [canCheckOut] is false while a line has a stock problem. */
data class CartState(
    val lines: List<CartLineState> = emptyList(),
    val total: Money? = null,
    val itemCount: Int = 0,
    val phase: ScreenPhase = ScreenPhase.Idle,
    val stock: Map<VariantId, Int> = emptyMap(),
    val isCheckingStock: Boolean = false,
) {
    val hasStockProblem: Boolean get() = lines.any { it.stockProblem != null }
    val canCheckOut: Boolean get() = lines.isNotEmpty() && !hasStockProblem && !isCheckingStock
}

sealed interface CartIntent {
    data object Appear : CartIntent
    data class Loaded(val cart: Cart) : CartIntent
    data class StockLoaded(val result: StockResult) : CartIntent
    data class QuantityStepped(val id: VariantId, val delta: Int) : CartIntent
    data class Remove(val id: VariantId) : CartIntent
    data class Add(val snapshot: CartProductSnapshot) : CartIntent
    data object Checkout : CartIntent
    data class CheckoutChecked(val result: StockResult) : CartIntent
}

sealed interface CartEffect {
    data object OpenCheckout : CartEffect
}

internal sealed interface CartCommand {
    data object Observe : CartCommand, KeyedCommand {
        override val operationKey: String = "cart.observe"
    }
    data class LoadStock(val ids: Set<VariantId>) : CartCommand, KeyedCommand {
        override val operationKey: String = "cart.stock"
    }

    /** Separate from [LoadStock], so a later load cannot cancel a checkout that is waiting. */
    data class CheckBeforeCheckout(val ids: Set<VariantId>) : CartCommand
    data class StepQuantity(val id: VariantId, val delta: Int) : CartCommand
    data class Remove(val id: VariantId) : CartCommand
    data class Add(val snapshot: CartProductSnapshot) : CartCommand
}

internal val cartReducer = Reducer<CartState, CartIntent, CartCommand, CartEffect> { state, intent ->
    when (intent) {
        CartIntent.Appear -> ReduceResult(
            if (state.phase == ScreenPhase.Idle) state.copy(phase = ScreenPhase.Loading) else state,
            commands = listOfNotNull(CartCommand.Observe, state.loadStock()),
        )
        is CartIntent.Loaded -> {
            val next = intent.cart.toState(state)
            val isNew = next.lines.any { it.variantId !in next.stock }
            ReduceResult(next, commands = listOfNotNull(next.loadStock().takeIf { isNew }))
        }
        is CartIntent.StockLoaded -> ReduceResult(state.with(intent.result))
        is CartIntent.QuantityStepped -> ReduceResult(
            state,
            commands = listOf(CartCommand.StepQuantity(intent.id, intent.delta)),
        )
        is CartIntent.Remove -> ReduceResult(state, commands = listOf(CartCommand.Remove(intent.id)))
        is CartIntent.Add -> ReduceResult(state, commands = listOf(CartCommand.Add(intent.snapshot)))
        CartIntent.Checkout -> if (!state.canCheckOut) {
            ReduceResult(state)
        } else {
            ReduceResult(
                state.copy(isCheckingStock = true),
                commands = listOf(CartCommand.CheckBeforeCheckout(state.ids())),
            )
        }
        is CartIntent.CheckoutChecked -> {
            // A failed check still opens checkout, because placing the order checks again.
            val next = state.with(intent.result).copy(isCheckingStock = false)
            ReduceResult(next, effects = if (next.canCheckOut) listOf(CartEffect.OpenCheckout) else emptyList())
        }
    }
}

private fun CartState.ids(): Set<VariantId> = lines.mapTo(mutableSetOf()) { it.variantId }

private fun CartState.loadStock(): CartCommand? =
    if (lines.isEmpty()) null else CartCommand.LoadStock(ids())

private fun CartState.with(result: StockResult): CartState {
    if (result !is StockResult.Known) return this
    val levels = stock + result.levels
    return copy(
        stock = levels,
        lines = lines.map { it.copy(stockProblem = stockProblem(it.quantity, levels[it.variantId])) },
    )
}

class CartStore(
    observeCart: ObserveCartUseCase,
    changeQuantity: ChangeCartQuantityUseCase,
    addToCart: AddToCartUseCase,
    checkStock: CheckStockUseCase,
) : Store<CartState, CartIntent, CartEffect> {
    private val store = MviStore(
        initialState = CartState(),
        reducer = cartReducer,
        commandHandler = { command, dispatch ->
            when (command) {
                CartCommand.Observe -> observeCart().collect { dispatch(CartIntent.Loaded(it)) }
                is CartCommand.LoadStock -> dispatch(CartIntent.StockLoaded(checkStock(command.ids)))
                is CartCommand.CheckBeforeCheckout -> dispatch(CartIntent.CheckoutChecked(checkStock(command.ids)))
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

/** Keeps the known stock levels, so a quantity change is judged at once. */
private fun Cart.toState(previous: CartState): CartState = previous.copy(
    lines = lines.map {
        CartLineState(
            variantId = it.snapshot.variantId,
            title = it.snapshot.title,
            variantLabel = it.snapshot.variantLabel,
            quantity = it.quantity,
            lineTotal = it.lineTotal,
            imageKey = it.snapshot.imageKey,
            stockProblem = stockProblem(it.quantity, previous.stock[it.snapshot.variantId]),
        )
    },
    total = total(),
    itemCount = itemCount,
    phase = if (lines.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
)
