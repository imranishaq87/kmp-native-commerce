package dev.imranishaq.commerce.android.feature.wishlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.formatMoney
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistEffect
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistIntent
import dev.imranishaq.commerce.feature.wishlist.presenter.WishlistStore

class WishlistViewModel : ViewModel() {
    val store: WishlistStore = CommerceBootstrap.wishlistStore()
    override fun onCleared() { store.close() }
}

@Composable
fun WishlistRoute(onProduct: (ProductId) -> Unit, viewModel: WishlistViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(WishlistIntent.Appear)
        viewModel.store.effects.collect { if (it is WishlistEffect.OpenProduct) onProduct(it.id) }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Wishlist", style = CommerceType.headline)
        if (state.phase == ScreenPhase.Empty) Text("No saved products yet.")
        state.items.forEach { item ->
            Column(Modifier.clickable { viewModel.store.dispatch(WishlistIntent.Open(item.id)) }.padding(CommerceSpace.sm)) {
                Text(item.title, style = CommerceType.title)
                Text(formatMoney(item.price))
            }
        }
    }
}
