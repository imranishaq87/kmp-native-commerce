package dev.imranishaq.commerce.feature.catalog.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.KeyedCommand
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.catalog.api.CatalogResult
import dev.imranishaq.commerce.feature.catalog.domain.LoadCatalogPageUseCase
import dev.imranishaq.commerce.feature.catalog.domain.LoadProductUseCase
import dev.imranishaq.commerce.feature.catalog.model.Product
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class CatalogItem(
    val id: ProductId,
    val title: String,
    val price: dev.imranishaq.commerce.core.model.Money,
)

data class CatalogState(
    val query: String = "",
    val items: List<CatalogItem> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val freshness: Freshness = Freshness.Network,
    val phase: ScreenPhase = ScreenPhase.Idle,
)

sealed interface CatalogIntent {
    data object Appear : CatalogIntent
    data class QueryChanged(val value: String) : CatalogIntent
    data object LoadMore : CatalogIntent
    data object Retry : CatalogIntent
    data class Loaded(
        val query: String,
        val page: Int,
        val items: List<CatalogItem>,
        val hasMore: Boolean,
        val freshness: Freshness,
        val append: Boolean,
    ) : CatalogIntent
    data class Failed(val query: String, val error: AppError) : CatalogIntent
    data class Open(val id: ProductId) : CatalogIntent
}

sealed interface CatalogEffect {
    data class OpenProduct(val id: ProductId) : CatalogEffect
}

internal sealed interface CatalogCommand {
    data class Load(val page: Int, val query: String, val append: Boolean) : CatalogCommand, KeyedCommand {
        override val operationKey: String = "catalog"
    }
}

internal val catalogReducer = Reducer<CatalogState, CatalogIntent, CatalogCommand, CatalogEffect> { state, intent ->
    when (intent) {
        CatalogIntent.Appear, CatalogIntent.Retry -> ReduceResult(
            state.copy(phase = ScreenPhase.Loading),
            commands = listOf(CatalogCommand.Load(1, state.query, false)),
        )
        is CatalogIntent.QueryChanged -> ReduceResult(
            state.copy(query = intent.value, phase = ScreenPhase.Loading, items = emptyList()),
            commands = listOf(CatalogCommand.Load(1, intent.value, false)),
        )
        CatalogIntent.LoadMore -> if (!state.hasMore || state.phase == ScreenPhase.Loading) {
            ReduceResult(state)
        } else {
            ReduceResult(
                state.copy(phase = ScreenPhase.Refreshing),
                commands = listOf(CatalogCommand.Load(state.page + 1, state.query, true)),
            )
        }
        is CatalogIntent.Loaded -> {
            if (intent.query != state.query) ReduceResult(state)
            else {
                val items = if (intent.append) state.items + intent.items else intent.items
                ReduceResult(
                    state.copy(
                        items = items,
                        page = intent.page,
                        hasMore = intent.hasMore,
                        freshness = intent.freshness,
                        phase = if (items.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
                    ),
                )
            }
        }
        is CatalogIntent.Failed -> if (intent.query != state.query) ReduceResult(state)
        else if (state.items.isNotEmpty()) ReduceResult(state.copy(phase = ScreenPhase.Content))
        else ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error)))
        is CatalogIntent.Open -> ReduceResult(state, effects = listOf(CatalogEffect.OpenProduct(intent.id)))
    }
}

class CatalogStore(
    loadPage: LoadCatalogPageUseCase,
) : Store<CatalogState, CatalogIntent, CatalogEffect> {
    private val store = MviStore(
        initialState = CatalogState(),
        reducer = catalogReducer,
        commandHandler = { command, dispatch ->
            when (command) {
                is CatalogCommand.Load -> try {
                    when (val result = loadPage(command.page, command.query)) {
                        is CatalogResult.Ok -> dispatch(
                            CatalogIntent.Loaded(
                                query = command.query,
                                page = result.value.page,
                                items = result.value.items.map { CatalogItem(it.id, it.title, it.price) },
                                hasMore = result.value.hasMore,
                                freshness = result.freshness,
                                append = command.append,
                            ),
                        )
                        is CatalogResult.Err -> dispatch(CatalogIntent.Failed(command.query, result.error))
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                }
            }
        },
    )

    override val state: StateFlow<CatalogState> = store.state
    override val effects: Flow<CatalogEffect> = store.effects
    override fun dispatch(intent: CatalogIntent) = store.dispatch(intent)
    override fun close() = store.close()
}

data class ProductDetailsState(
    val product: Product? = null,
    val freshness: Freshness = Freshness.Network,
    val phase: ScreenPhase = ScreenPhase.Idle,
)

sealed interface ProductDetailsIntent {
    data object Appear : ProductDetailsIntent
    data object Retry : ProductDetailsIntent
    data class Loaded(val product: Product, val freshness: Freshness) : ProductDetailsIntent
    data class Failed(val error: AppError) : ProductDetailsIntent
    data object AddToCart : ProductDetailsIntent
    data object ToggleWishlist : ProductDetailsIntent
}

sealed interface ProductDetailsEffect {
    data class AddToCart(val product: Product) : ProductDetailsEffect
    data class ToggleWishlist(val product: Product) : ProductDetailsEffect
}

internal sealed interface ProductDetailsCommand {
    data object Load : ProductDetailsCommand
}

class ProductDetailsStore(
    private val productId: ProductId,
    loadProduct: LoadProductUseCase,
) : Store<ProductDetailsState, ProductDetailsIntent, ProductDetailsEffect> {
    private val store = MviStore(
        initialState = ProductDetailsState(),
        reducer = Reducer<ProductDetailsState, ProductDetailsIntent, ProductDetailsCommand, ProductDetailsEffect> { state, intent ->
            when (intent) {
                ProductDetailsIntent.Appear, ProductDetailsIntent.Retry ->
                    ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(ProductDetailsCommand.Load))
                is ProductDetailsIntent.Loaded ->
                    ReduceResult(state.copy(product = intent.product, freshness = intent.freshness, phase = ScreenPhase.Content))
                is ProductDetailsIntent.Failed -> ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error)))
                ProductDetailsIntent.AddToCart -> state.product?.let {
                    ReduceResult(state, effects = listOf(ProductDetailsEffect.AddToCart(it)))
                } ?: ReduceResult(state)
                ProductDetailsIntent.ToggleWishlist -> state.product?.let {
                    ReduceResult(state, effects = listOf(ProductDetailsEffect.ToggleWishlist(it)))
                } ?: ReduceResult(state)
            }
        },
        commandHandler = { _, dispatch ->
            try {
                when (val result = loadProduct(productId)) {
                    is CatalogResult.Ok -> dispatch(ProductDetailsIntent.Loaded(result.value, result.freshness))
                    is CatalogResult.Err -> dispatch(ProductDetailsIntent.Failed(result.error))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        },
    )

    override val state: StateFlow<ProductDetailsState> = store.state
    override val effects: Flow<ProductDetailsEffect> = store.effects
    override fun dispatch(intent: ProductDetailsIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
