package dev.imranishaq.commerce.android.feature.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutEffect
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutIntent
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutStore

class CheckoutViewModel : ViewModel() {
    val store: CheckoutStore = CommerceBootstrap.checkoutStore()
    override fun onCleared() { store.close() }
}

@Composable
fun CheckoutRoute(onPlaced: (OrderId) -> Unit, viewModel: CheckoutViewModel = viewModel()) {
    val state by viewModel.store.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel.store) {
        viewModel.store.dispatch(CheckoutIntent.Appear)
        viewModel.store.effects.collect { if (it is CheckoutEffect.OpenOrder) onPlaced(it.id) }
    }
    Column(Modifier.fillMaxSize().padding(CommerceSpace.lg), verticalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
        Text("Checkout", style = CommerceType.headline)
        Text("Mock payment method: ${state.paymentMethodId}")
        if (state.phase == ScreenPhase.Empty) Text("Add items to the cart before placing an order.")
        OutlinedTextField(state.address, { viewModel.store.dispatch(CheckoutIntent.AddressChanged(it)) }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
        if (state.addressStatus is FieldStatus.Invalid) Text((state.addressStatus as FieldStatus.Invalid).code)
        if (state.phase is ScreenPhase.Failed) Text("Order was not placed. You can try again.")
        Button(
            onClick = { viewModel.store.dispatch(CheckoutIntent.Submit) },
            enabled = state.canSubmit,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Place order") }
    }
}
