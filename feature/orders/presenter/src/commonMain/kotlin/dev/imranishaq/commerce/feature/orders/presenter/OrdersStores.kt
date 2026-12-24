package dev.imranishaq.commerce.feature.orders.presenter

import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.orders.domain.LoadOrderUseCase
import dev.imranishaq.commerce.feature.orders.domain.LoadOrdersUseCase
import dev.imranishaq.commerce.feature.orders.model.OrderDetails
import dev.imranishaq.commerce.feature.orders.model.OrderSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class OrdersState(
    val orders: List<OrderSummary> = emptyList(),
    val phase: ScreenPhase = ScreenPhase.Idle,
)

sealed interface OrdersIntent {
    data object Appear : OrdersIntent
    data class Loaded(val orders: List<OrderSummary>) : OrdersIntent
    data class Open(val id: OrderId) : OrdersIntent
}

sealed interface OrdersEffect {
    data class OpenOrder(val id: OrderId) : OrdersEffect
}

class OrdersStore(
    load: LoadOrdersUseCase,
) : Store<OrdersState, OrdersIntent, OrdersEffect> {
    private val store = MviStore(
        initialState = OrdersState(),
        reducer = Reducer<OrdersState, OrdersIntent, Unit, OrdersEffect> { state, intent ->
            when (intent) {
                OrdersIntent.Appear -> ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(Unit))
                is OrdersIntent.Loaded -> ReduceResult(
                    state.copy(
                        orders = intent.orders,
                        phase = if (intent.orders.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
                    ),
                )
                is OrdersIntent.Open -> ReduceResult(state, effects = listOf(OrdersEffect.OpenOrder(intent.id)))
            }
        },
        commandHandler = { _, dispatch -> dispatch(OrdersIntent.Loaded(load())) },
    )

    override val state: StateFlow<OrdersState> = store.state
    override val effects: Flow<OrdersEffect> = store.effects
    override fun dispatch(intent: OrdersIntent) = store.dispatch(intent)
    override fun close() = store.close()
}

data class OrderDetailsState(
    val details: OrderDetails? = null,
    val phase: ScreenPhase = ScreenPhase.Idle,
)

sealed interface OrderDetailsIntent {
    data object Appear : OrderDetailsIntent
    data class Loaded(val details: OrderDetails?) : OrderDetailsIntent
}

class OrderDetailsStore(
    private val orderId: OrderId,
    load: LoadOrderUseCase,
) : Store<OrderDetailsState, OrderDetailsIntent, Nothing> {
    private val store = MviStore<OrderDetailsState, OrderDetailsIntent, Unit, Nothing>(
        initialState = OrderDetailsState(),
        reducer = Reducer<OrderDetailsState, OrderDetailsIntent, Unit, Nothing> { state, intent ->
            when (intent) {
                OrderDetailsIntent.Appear ->
                    ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(Unit))
                is OrderDetailsIntent.Loaded -> ReduceResult(
                    state.copy(
                        details = intent.details,
                        phase = if (intent.details == null) ScreenPhase.Empty else ScreenPhase.Content,
                    ),
                )
            }
        },
        commandHandler = { _, dispatch -> dispatch(OrderDetailsIntent.Loaded(load(orderId))) },
    )

    override val state: StateFlow<OrderDetailsState> = store.state
    override val effects: Flow<Nothing> = store.effects
    override fun dispatch(intent: OrderDetailsIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
