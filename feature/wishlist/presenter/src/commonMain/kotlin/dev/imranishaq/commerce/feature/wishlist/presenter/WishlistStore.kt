package dev.imranishaq.commerce.feature.wishlist.presenter

import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.wishlist.domain.LoadWishlistUseCase
import dev.imranishaq.commerce.feature.wishlist.domain.ToggleWishlistUseCase
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class WishlistState(
    val items: List<WishlistSnapshot> = emptyList(),
    val phase: ScreenPhase = ScreenPhase.Idle,
)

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
    data object Load : WishlistCommand
    data class Toggle(val snapshot: WishlistSnapshot) : WishlistCommand
}

class WishlistStore(
    load: LoadWishlistUseCase,
    toggle: ToggleWishlistUseCase,
) : Store<WishlistState, WishlistIntent, WishlistEffect> {
    private val store = MviStore(
        initialState = WishlistState(),
        reducer = Reducer<WishlistState, WishlistIntent, WishlistCommand, WishlistEffect> { state, intent ->
            when (intent) {
                WishlistIntent.Appear -> ReduceResult(
                    state.copy(phase = ScreenPhase.Loading),
                    commands = listOf(WishlistCommand.Load),
                )
                is WishlistIntent.Loaded -> ReduceResult(
                    state.copy(
                        items = intent.items,
                        phase = if (intent.items.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
                    ),
                )
                is WishlistIntent.Toggle -> ReduceResult(state, commands = listOf(WishlistCommand.Toggle(intent.snapshot)))
                is WishlistIntent.Open -> ReduceResult(state, effects = listOf(WishlistEffect.OpenProduct(intent.id)))
            }
        },
        commandHandler = { command, dispatch ->
            val items = when (command) {
                WishlistCommand.Load -> load()
                is WishlistCommand.Toggle -> toggle(command.snapshot)
            }
            dispatch(WishlistIntent.Loaded(items))
        },
    )

    override val state: StateFlow<WishlistState> = store.state
    override val effects: Flow<WishlistEffect> = store.effects
    override fun dispatch(intent: WishlistIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
