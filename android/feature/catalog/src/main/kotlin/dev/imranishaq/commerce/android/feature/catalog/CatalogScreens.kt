package dev.imranishaq.commerce.android.feature.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogEffect
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogIntent
import dev.imranishaq.commerce.feature.catalog.presenter.CatalogStore
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsEffect
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsIntent
import dev.imranishaq.commerce.feature.catalog.presenter.ProductDetailsStore
import dev.imranishaq.commerce.feature.catalog.model.Product

class CatalogViewModel : ViewModel() {
    val store: CatalogStore = CommerceBootstrap.catalogStore()
    override fun onCleared() { store.close() }
}

class ProductViewModel(id: String) : ViewModel() {
    val store: ProductDetailsStore = CommerceBootstrap.productStore(id)
    override fun onCleared() { store.close() }
}

@Composable
fun CatalogRoute(onProduct: (ProductId) -> Unit, viewModel: CatalogViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(CatalogIntent.Appear)
        viewModel.store.effects.collect { if (it is CatalogEffect.OpenProduct) onProduct(it.id) }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Catalog", style = CommerceType.headline)
        OutlinedTextField(state.query, { viewModel.store.dispatch(CatalogIntent.QueryChanged(it)) }, label = { Text("Search") }, modifier = Modifier.fillMaxWidth())
        when (state.phase) {
            ScreenPhase.Loading, ScreenPhase.Idle -> Text("Loading products…")
            ScreenPhase.Empty -> Text("No products match this search.")
            is ScreenPhase.Failed -> {
                Text("Could not load the catalog.")
                Button(onClick = { viewModel.store.dispatch(CatalogIntent.Retry) }) { Text("Retry") }
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(CommerceSpace.sm)) {
                items(state.items, key = { it.id.value }) { item ->
                    Column(Modifier.fillMaxWidth().clickable { viewModel.store.dispatch(CatalogIntent.Open(item.id)) }.padding(CommerceSpace.sm)) {
                        Text(item.title, style = CommerceType.title)
                        Text(formatMoney(item.price), style = CommerceType.body)
                    }
                }
                if (state.hasMore) item { Button(onClick = { viewModel.store.dispatch(CatalogIntent.LoadMore) }) { Text("Load more") } }
            }
        }
    }
}

@Composable
fun ProductRoute(productId: String, onAddToCart: (Product) -> Unit, onToggleWishlist: (Product) -> Unit) {
    val viewModel: ProductViewModel = viewModel(key = productId) { ProductViewModel(productId) }
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(ProductDetailsIntent.Appear)
        viewModel.store.effects.collect { effect ->
            when (effect) {
                is ProductDetailsEffect.AddToCart -> onAddToCart(effect.product)
                is ProductDetailsEffect.ToggleWishlist -> onToggleWishlist(effect.product)
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        when (val phase = state.phase) {
            ScreenPhase.Loading, ScreenPhase.Idle -> Text("Loading product…")
            is ScreenPhase.Failed -> {
                Text("Could not load this product.")
                Button(onClick = { viewModel.store.dispatch(ProductDetailsIntent.Retry) }) { Text("Retry") }
            }
            else -> state.product?.let { product ->
                Text(product.title, style = CommerceType.headline)
                Text(formatMoney(product.price), style = CommerceType.title)
                Text(product.description, style = CommerceType.body)
                Button(onClick = { viewModel.store.dispatch(ProductDetailsIntent.AddToCart) }) { Text("Add to cart") }
                Button(onClick = { viewModel.store.dispatch(ProductDetailsIntent.ToggleWishlist) }) { Text("Toggle wishlist") }
            }
        }
    }
}
