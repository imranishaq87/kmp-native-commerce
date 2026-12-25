package dev.imranishaq.commerce.feature.wishlist.presenter

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.KeyedCommand
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.wishlist.domain.ObserveWishlistUseCase
import dev.imranishaq.commerce.feature.wishlist.domain.ToggleWishlistUseCase
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class WishlistState(
    val items: List<WishlistSnapshot> = emptyList(),
    val phase: ScreenPhase = ScreenPhase.Idle,
) {
    fun contains(id: ProductId): Boolean = items.any { it.id == id }
}

sealed interface WishlistIntent {
    data object Appear : WishlistIntent
    data class Loaded(val items: List<WishlistSnapshot>) : WishlistIntent
    data class Toggle(val snapshot: WishlistSnapshot) : WishlistIntent
    data class Open(val id: ProductId) : WishlistIntent
}

sealed interface WishlistEffect {
    data class OpenProduct(val id: ProductId) : WishlistEffect
}

internal sealed interface WishlistCommand {
    data object Observe : WishlistCommand, KeyedCommand {
        override val operationKey: String = "wishlist.observe"
    }
    data class Toggle(val snapshot: WishlistSnapshot) : WishlistCommand
}

class WishlistStore(
    observe: ObserveWishlistUseCase,
    toggle: ToggleWishlistUseCase,
) : Store<WishlistState, WishlistIntent, WishlistEffect> {
    private val store = MviStore(
        initialState = WishlistState(),
        reducer = Reducer<WishlistState, WishlistIntent, WishlistCommand, WishlistEffect> { state, intent ->
            when (intent) {
                WishlistIntent.Appear -> ReduceResult(
                    if (state.phase == ScreenPhase.Idle) state.copy(phase = ScreenPhase.Loading) else state,
                    commands = listOf(WishlistCommand.Observe),
                )
                is WishlistIntent.Loaded -> ReduceResult(
                    state.copy(
                        items = intent.items,
                        phase = if (intent.items.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
                    ),
                )
                is WishlistIntent.Toggle ->
                    ReduceResult(state, commands = listOf(WishlistCommand.Toggle(intent.snapshot)))
                is WishlistIntent.Open -> ReduceResult(state, effects = listOf(WishlistEffect.OpenProduct(intent.id)))
            }
        },
        commandHandler = { command, dispatch ->
            when (command) {
                WishlistCommand.Observe -> observe().collect { dispatch(WishlistIntent.Loaded(it)) }
                is WishlistCommand.Toggle -> toggle(command.snapshot)
            }
        },
    )

    override val state: StateFlow<WishlistState> = store.state
    override val effects: Flow<WishlistEffect> = store.effects
    override fun dispatch(intent: WishlistIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
