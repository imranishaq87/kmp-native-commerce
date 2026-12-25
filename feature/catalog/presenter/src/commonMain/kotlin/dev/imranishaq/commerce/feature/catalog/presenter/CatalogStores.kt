package dev.imranishaq.commerce.feature.catalog.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.CommandHandler
import dev.imranishaq.commerce.core.mvi.KeyedCommand
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.catalog.api.CatalogResult
import dev.imranishaq.commerce.feature.catalog.domain.LoadCatalogPageUseCase
import dev.imranishaq.commerce.feature.catalog.domain.LoadCategoriesUseCase
import dev.imranishaq.commerce.feature.catalog.model.CatalogFilter
import dev.imranishaq.commerce.feature.catalog.model.Product
import dev.imranishaq.commerce.feature.catalog.model.ProductCategory
import dev.imranishaq.commerce.feature.catalog.model.discountPercent
import dev.imranishaq.commerce.feature.catalog.model.hasPriceRange
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

private const val SEARCH_DEBOUNCE_MS = 250L

data class CatalogItem(
    val id: ProductId,
    val title: String,
    val price: Money,
    val compareAtPrice: Money? = null,
    val discountPercent: Int? = null,
    /** Null when nobody has rated the product. */
    val rating: Double? = null,
    val imageKey: String = "",
    val featured: Boolean = false,
    val hasPriceRange: Boolean = false,
)

data class CatalogState(
    val filter: CatalogFilter = CatalogFilter(),
    val categories: List<ProductCategory> = emptyList(),
    val items: List<CatalogItem> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val freshness: Freshness = Freshness.Network,
    val phase: ScreenPhase = ScreenPhase.Idle,
) {
    /** Shown only on the unfiltered home, so search results stay a plain list. */
    val featured: CatalogItem? get() = if (filter.isEmpty) items.firstOrNull { it.featured } else null
    val deals: List<CatalogItem>
        get() = if (filter.isEmpty) items.filter { it.discountPercent != null && !it.featured } else emptyList()
}

sealed interface CatalogIntent {
    data object Appear : CatalogIntent
    data class QueryChanged(val value: String) : CatalogIntent
    data class CategorySelected(val id: String?) : CatalogIntent
    data object LoadMore : CatalogIntent
    data object Refresh : CatalogIntent
    data object Retry : CatalogIntent
    data class CategoriesLoaded(val categories: List<ProductCategory>) : CatalogIntent
    data class Loaded(val filter: CatalogFilter, val result: CatalogPage) : CatalogIntent
    data class Failed(val filter: CatalogFilter, val error: AppError) : CatalogIntent
    data class Open(val id: ProductId) : CatalogIntent
}

data class CatalogPage(
    val page: Int,
    val items: List<CatalogItem>,
    val hasMore: Boolean,
    val freshness: Freshness = Freshness.Network,
)

sealed interface CatalogEffect {
    data class OpenProduct(val id: ProductId) : CatalogEffect
}

internal sealed interface CatalogCommand {
    data class Load(
        val page: Int,
        val filter: CatalogFilter,
        val delayMillis: Long = 0,
    ) : CatalogCommand, KeyedCommand {
        override val operationKey: String = "catalog"
    }
    data object LoadCategories : CatalogCommand
}

private typealias CatalogReduceResult = ReduceResult<CatalogState, CatalogCommand, CatalogEffect>

internal val catalogReducer = Reducer<CatalogState, CatalogIntent, CatalogCommand, CatalogEffect> { state, intent ->
    when (intent) {
        CatalogIntent.Appear -> if (state.phase == ScreenPhase.Idle) load(state) else ReduceResult(state)
        CatalogIntent.Retry -> load(state)
        CatalogIntent.Refresh -> load(state).copy(state = state.copy(phase = ScreenPhase.Refreshing))
        is CatalogIntent.QueryChanged ->
            applyFilter(state, state.filter.copy(query = intent.value), SEARCH_DEBOUNCE_MS)
        is CatalogIntent.CategorySelected -> applyFilter(state, state.filter.copy(categoryId = intent.id), 0)
        CatalogIntent.LoadMore -> if (!state.hasMore || state.phase != ScreenPhase.Content) {
            ReduceResult(state)
        } else {
            ReduceResult(
                state.copy(phase = ScreenPhase.Refreshing),
                commands = listOf(CatalogCommand.Load(state.page + 1, state.filter)),
            )
        }
        is CatalogIntent.CategoriesLoaded -> ReduceResult(state.copy(categories = intent.categories))
        is CatalogIntent.Loaded -> loaded(state, intent)
        is CatalogIntent.Failed -> when {
            intent.filter != state.filter -> ReduceResult(state)
            state.items.isNotEmpty() -> ReduceResult(state.copy(phase = ScreenPhase.Content))
            else -> ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error)))
        }
        is CatalogIntent.Open -> ReduceResult(state, effects = listOf(CatalogEffect.OpenProduct(intent.id)))
    }
}

/** Categories load again until they arrive, for example after a start without a network. */
private fun load(state: CatalogState): CatalogReduceResult {
    val page = CatalogCommand.Load(1, state.filter)
    return ReduceResult(
        state.copy(phase = ScreenPhase.Loading),
        commands = if (state.categories.isEmpty()) listOf(page, CatalogCommand.LoadCategories) else listOf(page),
    )
}

private fun applyFilter(state: CatalogState, filter: CatalogFilter, delayMillis: Long): CatalogReduceResult =
    if (filter == state.filter) {
        ReduceResult(state)
    } else {
        ReduceResult(
            state.copy(filter = filter, phase = ScreenPhase.Loading, items = emptyList(), hasMore = false),
            commands = listOf(CatalogCommand.Load(1, filter, delayMillis)),
        )
    }

private fun loaded(state: CatalogState, intent: CatalogIntent.Loaded): CatalogReduceResult {
    if (intent.filter != state.filter) return ReduceResult(state)
    val result = intent.result
    val items = if (result.page == 1) result.items else state.items + result.items
    return ReduceResult(
        state.copy(
            items = items,
            page = result.page,
            hasMore = result.hasMore,
            freshness = result.freshness,
            phase = if (items.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
        ),
    )
}

class CatalogStore(
    loadPage: LoadCatalogPageUseCase,
    loadCategories: LoadCategoriesUseCase,
) : Store<CatalogState, CatalogIntent, CatalogEffect> {
    private val store = MviStore(
        initialState = CatalogState(),
        reducer = catalogReducer,
        commandHandler = catalogCommands(loadPage, loadCategories),
    )

    override val state: StateFlow<CatalogState> = store.state
    override val effects: Flow<CatalogEffect> = store.effects
    override fun dispatch(intent: CatalogIntent) = store.dispatch(intent)
    override fun close() = store.close()
}

private fun catalogCommands(
    loadPage: LoadCatalogPageUseCase,
    loadCategories: LoadCategoriesUseCase,
) = CommandHandler<CatalogCommand, CatalogIntent> { command, dispatch ->
    when (command) {
        is CatalogCommand.Load -> {
            delay(command.delayMillis)
            when (val result = loadPage(command.page, command.filter)) {
                is CatalogResult.Ok -> {
                    val page = result.value
                    val items = page.items.map { it.toItem() }
                    dispatch(
                        CatalogIntent.Loaded(
                            command.filter,
                            CatalogPage(page.page, items, page.hasMore, result.freshness),
                        ),
                    )
                }
                is CatalogResult.Err -> dispatch(CatalogIntent.Failed(command.filter, result.error))
            }
        }
        CatalogCommand.LoadCategories -> {
            val result = loadCategories()
            if (result is CatalogResult.Ok) dispatch(CatalogIntent.CategoriesLoaded(result.value))
        }
    }
}

private fun Product.toItem() = CatalogItem(
    id = id,
    title = title,
    price = price,
    compareAtPrice = details.compareAtPrice,
    discountPercent = discountPercent,
    rating = details.rating.takeIf { details.reviewCount > 0 },
    imageKey = details.imageKey,
    featured = details.featured,
    hasPriceRange = hasPriceRange,
)
