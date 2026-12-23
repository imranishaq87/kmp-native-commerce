package dev.imranishaq.commerce.android.feature.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.cart.presenter.CartEffect
import dev.imranishaq.commerce.feature.cart.presenter.CartIntent
import dev.imranishaq.commerce.feature.cart.presenter.CartStore

class CartViewModel : ViewModel() {
    val store: CartStore = CommerceBootstrap.cartStore()
    override fun onCleared() { store.close() }
}

@Composable
fun CartRoute(onCheckout: () -> Unit, viewModel: CartViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(CartIntent.Appear)
        viewModel.store.effects.collect { if (it is CartEffect.OpenCheckout) onCheckout() }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Cart", style = CommerceType.headline)
        if (state.phase == ScreenPhase.Empty) Text("Your cart is empty.")
        state.lines.forEach { line ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(line.title, style = CommerceType.title)
                    Text(formatMoney(line.lineTotal))
                }
                Row {
                    Button(onClick = { viewModel.store.dispatch(CartIntent.QuantityChanged(line.id, line.quantity - 1)) }) { Text("-") }
                    Text("${line.quantity}", modifier = Modifier.padding(CommerceSpace.sm))
                    Button(onClick = { viewModel.store.dispatch(CartIntent.QuantityChanged(line.id, line.quantity + 1)) }) { Text("+") }
                }
            }
        }
        state.total?.let { Text("Total ${formatMoney(it)}", style = CommerceType.title) }
        Button(onClick = { viewModel.store.dispatch(CartIntent.Checkout) }, enabled = state.lines.isNotEmpty()) { Text("Checkout") }
    }
}
