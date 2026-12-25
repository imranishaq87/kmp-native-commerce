package dev.imranishaq.commerce.android.feature.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.DiscountBadge
import dev.imranishaq.commerce.android.designsystem.ErrorView
import dev.imranishaq.commerce.android.designsystem.MessageView
import dev.imranishaq.commerce.android.designsystem.Price
import dev.imranishaq.commerce.android.designsystem.ProductCard
import dev.imranishaq.commerce.android.designsystem.ProductCardModel
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.android.designsystem.SearchField
import dev.imranishaq.commerce.android.designsystem.Skeleton
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.Freshness
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogEffect
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogIntent
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogItem
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogState
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogStore

class CatalogViewModel : ViewModel() {
    val store: CatalogStore = CommerceBootstrap.catalogStore()
    override fun onCleared() = store.close()
}

private const val LOAD_MORE_DISTANCE = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogRoute(
    savedIds: Set<ProductId>,
    onProduct: (ProductId) -> Unit,
    onToggleSaved: (CatalogItem) -> Unit,
    viewModel: CatalogViewModel = viewModel(),
) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) {
        store.dispatch(CatalogIntent.Appear)
        store.effects.collect { if (it is CatalogEffect.OpenProduct) onProduct(it.id) }
    }
    val grid = rememberLazyGridState()
    ClearFocusOnDrag(grid)
    LoadMoreOnScroll(grid) { store.dispatch(CatalogIntent.LoadMore) }
    PullToRefreshBox(
        isRefreshing = state.phase == ScreenPhase.Refreshing && state.page == 1 && !grid.canScrollBackward,
        onRefresh = { store.dispatch(CatalogIntent.Refresh) },
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            state = grid,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(CommerceSpace.lg),
            horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md),
            verticalArrangement = Arrangement.spacedBy(CommerceSpace.lg),
        ) {
            fullWidth("header") { Header(state, store::dispatch) }
            state.featured?.let { item ->
                fullWidth("featured") { FeaturedBanner(item) { store.dispatch(CatalogIntent.Open(item.id)) } }
            }
            if (state.deals.isNotEmpty()) {
                fullWidth("deals") { Deals(state.deals) { store.dispatch(CatalogIntent.Open(it)) } }
            }
            products(state, savedIds, store::dispatch, onToggleSaved)
        }
    }
}

private fun LazyGridScope.fullWidth(key: String, content: @Composable () -> Unit) =
    item(key, span = { GridItemSpan(maxLineSpan) }) { content() }

private fun LazyGridScope.products(
    state: CatalogState,
    savedIds: Set<ProductId>,
    dispatch: (CatalogIntent) -> Unit,
    onToggleSaved: (CatalogItem) -> Unit,
) {
    when (val phase = state.phase) {
        ScreenPhase.Idle, ScreenPhase.Loading -> items(count = 6) { SkeletonCard() }
        ScreenPhase.Empty -> fullWidth("empty") {
            MessageView(
                DsR.drawable.ic_search,
                stringResource(R.string.catalog_empty_title),
                stringResource(R.string.catalog_empty_body),
            )
        }
        is ScreenPhase.Failed -> fullWidth("error") {
            ErrorView(phase.error, { dispatch(CatalogIntent.Retry) })
        }
        else -> {
            fullWidth("title") {
                val title = if (state.filter.isEmpty) R.string.catalog_all else R.string.catalog_results
                Text(stringResource(title), style = CommerceType.title)
            }
            gridItems(state.items, key = { it.id.value }) { item ->
                ProductCard(
                    ProductCardModel(
                        item.title,
                        item.imageKey,
                        item.price,
                        item.compareAtPrice,
                        item.discountPercent,
                        item.rating,
                        item.hasPriceRange,
                    ),
                    saved = item.id in savedIds,
                    onOpen = { dispatch(CatalogIntent.Open(item.id)) },
                    onToggleSaved = { onToggleSaved(item) },
                )
            }
        }
    }
}

/** Browsing the results closes the search keyboard, which would otherwise cover them. */
@Composable
private fun ClearFocusOnDrag(grid: LazyGridState) {
    val focusManager = LocalFocusManager.current
    val dragged by grid.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(dragged) { if (dragged) focusManager.clearFocus() }
}

@Composable
private fun LoadMoreOnScroll(grid: LazyGridState, onLoadMore: () -> Unit) {
    LaunchedEffect(grid) {
        snapshotFlow {
            val layout = grid.layoutInfo
            val last = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            last to layout.totalItemsCount
        }.collect { (last, total) -> if (last >= total - LOAD_MORE_DISTANCE) onLoadMore() }
    }
}

@Composable
private fun Header(state: CatalogState, dispatch: (CatalogIntent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text(stringResource(R.string.catalog_title), style = CommerceType.display)
        SearchField(state.filter.query, { dispatch(CatalogIntent.QueryChanged(it)) })
        if (state.freshness is Freshness.Cached) {
            Text(
                stringResource(R.string.catalog_cached),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = CommerceType.bodySmall,
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.sm)) {
            item { CategoryChip(stringResource(R.string.category_all), state.filter.categoryId == null) {
                dispatch(CatalogIntent.CategorySelected(null))
            } }
            items(state.categories, key = { it.id }) { category ->
                CategoryChip(category.name, state.filter.categoryId == category.id) {
                    dispatch(CatalogIntent.CategorySelected(category.id))
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(name: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(name, Modifier.padding(vertical = CommerceSpace.sm), style = CommerceType.bodySmallStrong) },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Composable
private fun FeaturedBanner(item: CatalogItem, onClick: () -> Unit) {
    Surface(
        onClick,
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(Modifier.height(188.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.weight(1f).padding(CommerceSpace.lg),
                verticalArrangement = Arrangement.spacedBy(CommerceSpace.xs),
            ) {
                Text(stringResource(R.string.featured_label), style = CommerceType.label)
                Text(item.title, style = CommerceType.headline)
                Price(item.price, item.compareAtPrice, style = CommerceType.bodyStrong, from = item.hasPriceRange)
            }
            ProductImage(
                item.imageKey,
                Modifier.weight(1f).height(188.dp),
                shape = MaterialTheme.shapes.large,
            )
        }
    }
}

@Composable
private fun Deals(items: List<CatalogItem>, onOpen: (ProductId) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text(stringResource(R.string.deals_title), style = CommerceType.title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
            items(items, key = { it.id.value }) { item ->
                Column(
                    Modifier.width(132.dp).clip(MaterialTheme.shapes.medium).clickable { onOpen(item.id) },
                    verticalArrangement = Arrangement.spacedBy(CommerceSpace.xs),
                ) {
                    Box {
                        ProductImage(item.imageKey, Modifier.fillMaxWidth().aspectRatio(1f))
                        item.discountPercent?.let { DiscountBadge(it, Modifier.padding(CommerceSpace.sm)) }
                    }
                    Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = CommerceType.bodySmall)
                    Price(
                        item.price,
                        item.compareAtPrice,
                        style = CommerceType.bodySmallStrong,
                        from = item.hasPriceRange,
                    )
                }
            }
        }
    }
}

@Composable
private fun SkeletonCard() {
    Column(verticalArrangement = Arrangement.spacedBy(CommerceSpace.sm)) {
        Skeleton(Modifier.fillMaxWidth().aspectRatio(1f))
        Skeleton(Modifier.fillMaxWidth().height(16.dp))
        Skeleton(Modifier.width(72.dp).height(16.dp))
    }
}
