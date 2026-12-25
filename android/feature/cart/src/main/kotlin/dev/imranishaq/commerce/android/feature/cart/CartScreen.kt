package dev.imranishaq.commerce.android.feature.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.BottomActions
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTopBar
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.MessageAction
import dev.imranishaq.commerce.android.designsystem.MessageView
import dev.imranishaq.commerce.android.designsystem.PrimaryButton
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.android.designsystem.QuantityStepper
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.android.designsystem.StockNote
import dev.imranishaq.commerce.android.designsystem.SummaryRow
import dev.imranishaq.commerce.android.designsystem.VariantLabel
import dev.imranishaq.commerce.android.designsystem.formatMoney
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.cart.presenter.CartEffect
import dev.imranishaq.commerce.feature.cart.presenter.CartIntent
import dev.imranishaq.commerce.feature.cart.presenter.CartLineState
import dev.imranishaq.commerce.feature.cart.presenter.CartState
import dev.imranishaq.commerce.feature.cart.presenter.CartStore

class CartViewModel : ViewModel() {
    val store: CartStore = CommerceBootstrap.cartStore()
    override fun onCleared() = store.close()
}

@Composable
fun CartRoute(
    onCheckout: () -> Unit,
    onProduct: (VariantId) -> Unit,
    onBrowse: () -> Unit,
    viewModel: CartViewModel = viewModel(),
) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) {
        store.dispatch(CartIntent.Appear)
        store.effects.collect { if (it is CartEffect.OpenCheckout) onCheckout() }
    }
    Scaffold(
        topBar = { CommerceTopBar(stringResource(R.string.cart_title)) },
        bottomBar = { if (state.lines.isNotEmpty()) CartTotal(state) { store.dispatch(CartIntent.Checkout) } },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        if (state.phase == ScreenPhase.Empty) {
            MessageView(
                DsR.drawable.ic_bag,
                stringResource(R.string.cart_empty_title),
                stringResource(R.string.cart_empty_body),
                Modifier.padding(padding),
                MessageAction(stringResource(R.string.cart_browse), onBrowse),
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(CommerceSpace.lg),
                verticalArrangement = Arrangement.spacedBy(CommerceSpace.md),
            ) {
                items(state.lines, key = { it.variantId.value }) { line ->
                    CartRow(line, { onProduct(line.variantId) }) {
                        store.dispatch(CartIntent.QuantityStepped(line.variantId, it))
                    }
                }
            }
        }
    }
}

@Composable
private fun CartRow(line: CartLineState, onOpen: () -> Unit, onStep: (Int) -> Unit) {
    Surface(
        onOpen,
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(Modifier.padding(CommerceSpace.md), Arrangement.spacedBy(CommerceSpace.md)) {
            ProductImage(line.imageKey, Modifier.size(96.dp))
            Column(Modifier.weight(1f).heightIn(min = 96.dp), Arrangement.SpaceBetween) {
                Column {
                    Text(line.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = CommerceType.bodyStrong)
                    VariantLabel(line.variantLabel)
                    StockNote(line.stockProblem)
                }
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text(formatMoney(line.lineTotal), style = CommerceType.bodyStrong)
                    QuantityStepper(line.quantity, onStep)
                }
            }
        }
    }
}

@Composable
private fun CartTotal(state: CartState, onCheckout: () -> Unit) {
    BottomActions(clearsNavigationBar = false) {
        state.total?.let {
            SummaryRow(
                pluralStringResource(R.plurals.cart_subtotal, state.itemCount, state.itemCount),
                formatMoney(it),
                CommerceType.bodyStrong,
            )
        }
        if (state.hasStockProblem) {
            Text(
                stringResource(R.string.cart_stock_problem),
                color = MaterialTheme.colorScheme.error,
                style = CommerceType.bodySmall,
            )
        }
        PrimaryButton(
            stringResource(R.string.cart_checkout),
            onCheckout,
            Modifier.fillMaxWidth(),
            enabled = state.canCheckOut,
            loading = state.isCheckingStock,
        )
    }
}
