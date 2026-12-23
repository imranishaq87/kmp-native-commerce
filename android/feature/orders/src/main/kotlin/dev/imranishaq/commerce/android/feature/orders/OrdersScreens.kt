package dev.imranishaq.commerce.android.feature.orders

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
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.orders.presenter.OrderDetailsStore
import dev.imranishaq.commerce.feature.orders.presenter.OrdersEffect
import dev.imranishaq.commerce.feature.orders.presenter.OrdersIntent
import dev.imranishaq.commerce.feature.orders.presenter.OrdersStore
import dev.imranishaq.commerce.feature.orders.presenter.OrderDetailsIntent

class OrdersViewModel : ViewModel() {
    val store: OrdersStore = CommerceBootstrap.ordersStore()
    override fun onCleared() { store.close() }
}

class OrderDetailsViewModel(id: String) : ViewModel() {
    val store: OrderDetailsStore = CommerceBootstrap.orderStore(id)
    override fun onCleared() { store.close() }
}

@Composable
fun OrdersRoute(onOrder: (OrderId) -> Unit, viewModel: OrdersViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(OrdersIntent.Appear)
        viewModel.store.effects.collect { if (it is OrdersEffect.OpenOrder) onOrder(it.id) }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Orders", style = CommerceType.headline)
        if (state.phase == ScreenPhase.Empty) Text("No orders yet.")
        state.orders.forEach { order ->
            Column(Modifier.clickable { viewModel.store.dispatch(OrdersIntent.Open(order.id)) }.padding(CommerceSpace.sm)) {
                Text(order.id.value, style = CommerceType.title)
                Text(formatMoney(order.total))
            }
        }
    }
}

@Composable
fun OrderDetailsRoute(orderId: String) {
    val viewModel: OrderDetailsViewModel = viewModel(key = orderId) { OrderDetailsViewModel(orderId) }
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) { viewModel.store.dispatch(OrderDetailsIntent.Appear) }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Order", style = CommerceType.headline)
        state.details?.let { details ->
            Text(formatMoney(details.summary.total), style = CommerceType.title)
            details.lines.forEach { Text("${it.title} × ${it.quantity}") }
        }
    }
}
