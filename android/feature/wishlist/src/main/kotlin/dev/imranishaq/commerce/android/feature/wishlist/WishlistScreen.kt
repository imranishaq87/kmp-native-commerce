package dev.imranishaq.commerce.android.feature.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTopBar
import dev.imranishaq.commerce.android.designsystem.MessageAction
import dev.imranishaq.commerce.android.designsystem.MessageView
import dev.imranishaq.commerce.android.designsystem.ProductCard
import dev.imranishaq.commerce.android.designsystem.ProductCardModel
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistEffect
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistIntent
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistStore

class WishlistViewModel : ViewModel() {
    val store: WishlistStore = CommerceBootstrap.wishlistStore()
    override fun onCleared() = store.close()
}

@Composable
fun WishlistRoute(
    onProduct: (ProductId) -> Unit,
    onBrowse: () -> Unit,
    viewModel: WishlistViewModel = viewModel(),
) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) {
        store.dispatch(WishlistIntent.Appear)
        store.effects.collect { if (it is WishlistEffect.OpenProduct) onProduct(it.id) }
    }
    Scaffold(
        topBar = { CommerceTopBar(stringResource(R.string.wishlist_title)) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        if (state.phase == ScreenPhase.Empty) {
            MessageView(
                DsR.drawable.ic_heart,
                stringResource(R.string.wishlist_empty_title),
                stringResource(R.string.wishlist_empty_body),
                Modifier.padding(padding),
                MessageAction(stringResource(R.string.wishlist_browse), onBrowse),
            )
        } else {
            LazyVerticalGrid(
                GridCells.Adaptive(minSize = 156.dp),
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(CommerceSpace.lg),
                horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md),
                verticalArrangement = Arrangement.spacedBy(CommerceSpace.lg),
            ) {
                gridItems(state.items, key = { it.id.value }) { item ->
                    ProductCard(
                        ProductCardModel(item.title, item.imageKey, item.price),
                        saved = true,
                        onOpen = { store.dispatch(WishlistIntent.Open(item.id)) },
                        onToggleSaved = { store.dispatch(WishlistIntent.Toggle(item)) },
                    )
                }
            }
        }
    }
}
