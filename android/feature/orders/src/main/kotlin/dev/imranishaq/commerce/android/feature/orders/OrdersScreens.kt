package dev.imranishaq.commerce.android.feature.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.CommerceIcon
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTopBar
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.MessageView
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.android.designsystem.SectionCard
import dev.imranishaq.commerce.android.designsystem.SummaryRow
import dev.imranishaq.commerce.android.designsystem.VariantLabel
import dev.imranishaq.commerce.android.designsystem.formatMoney
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.orders.model.OrderDetails
import dev.imranishaq.commerce.feature.orders.model.OrderLine
import dev.imranishaq.commerce.feature.orders.model.OrderSummary
import dev.imranishaq.commerce.feature.orders.presenter.OrderDetailsIntent
import dev.imranishaq.commerce.feature.orders.presenter.OrderDetailsStore
import dev.imranishaq.commerce.feature.orders.presenter.OrdersEffect
import dev.imranishaq.commerce.feature.orders.presenter.OrdersIntent
import dev.imranishaq.commerce.feature.orders.presenter.OrdersStore
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class OrdersViewModel : ViewModel() {
    val store: OrdersStore = CommerceBootstrap.ordersStore()
    override fun onCleared() = store.close()
}

class OrderDetailsViewModel(id: String) : ViewModel() {
    val store: OrderDetailsStore = CommerceBootstrap.orderStore(id)
    override fun onCleared() = store.close()
}

private const val PREVIEW_IMAGES = 4

@Composable
fun OrdersRoute(onBack: () -> Unit, onOrder: (OrderId) -> Unit, viewModel: OrdersViewModel = viewModel()) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) {
        store.dispatch(OrdersIntent.Appear)
        store.effects.collect { if (it is OrdersEffect.OpenOrder) onOrder(it.id) }
    }
    Scaffold(
        topBar = { CommerceTopBar(stringResource(R.string.orders_title), onBack) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        if (state.phase == ScreenPhase.Empty) {
            MessageView(
                DsR.drawable.ic_box,
                stringResource(R.string.orders_empty_title),
                stringResource(R.string.orders_empty_body),
                Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(CommerceSpace.lg),
                verticalArrangement = Arrangement.spacedBy(CommerceSpace.md),
            ) {
                items(state.orders, key = { it.id.value }) { order ->
                    OrderCard(order) { store.dispatch(OrdersIntent.Open(order.id)) }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: OrderSummary, onOpen: () -> Unit) {
    Surface(
        onOpen,
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(CommerceSpace.lg), Arrangement.spacedBy(CommerceSpace.md)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column {
                    Text(formatDate(order.placedAtEpochSeconds), style = CommerceType.bodyStrong)
                    Text(
                        pluralStringResource(R.plurals.order_items, order.itemCount, order.itemCount),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = CommerceType.bodySmall,
                    )
                }
                Text(formatMoney(order.total), style = CommerceType.title)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.sm)) {
                order.imageKeys.take(PREVIEW_IMAGES).forEach { ProductImage(it, Modifier.size(56.dp)) }
            }
        }
    }
}

@Composable
fun OrderDetailsRoute(orderId: String, onBack: () -> Unit) {
    val store = viewModel(key = orderId) { OrderDetailsViewModel(orderId) }.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) { store.dispatch(OrderDetailsIntent.Appear) }
    Scaffold(
        topBar = { CommerceTopBar(stringResource(R.string.order_title), onBack) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        val details = state.details
        when {
            details != null -> OrderContent(details, Modifier.padding(padding))
            state.phase == ScreenPhase.Empty -> MessageView(
                DsR.drawable.ic_box,
                stringResource(R.string.order_missing_title),
                stringResource(R.string.order_missing_body),
                Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun OrderContent(details: OrderDetails, modifier: Modifier) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(CommerceSpace.lg),
        verticalArrangement = Arrangement.spacedBy(CommerceSpace.lg),
    ) {
        Surface(Modifier.fillMaxWidth(), MaterialTheme.shapes.large, MaterialTheme.colorScheme.primaryContainer) {
            Row(
                Modifier.padding(CommerceSpace.lg),
                Arrangement.spacedBy(CommerceSpace.md),
                Alignment.CenterVertically,
            ) {
                CommerceIcon(DsR.drawable.ic_check)
                Column {
                    Text(stringResource(R.string.order_placed), style = CommerceType.title)
                    Text(formatDate(details.summary.placedAtEpochSeconds), style = CommerceType.bodySmall)
                }
            }
        }
        SectionCard {
            details.lines.forEach { OrderRow(it) }
            HorizontalDivider()
            if (details.shipping.minor > 0) {
                SummaryRow(stringResource(R.string.order_delivery), formatMoney(details.shipping))
            }
            SummaryRow(
                stringResource(R.string.order_total),
                formatMoney(details.summary.total),
                CommerceType.bodyStrong,
            )
        }
        if (details.address.isNotBlank()) {
            SectionCard {
                Text(stringResource(R.string.order_address), style = CommerceType.bodyStrong)
                Text(details.address, color = MaterialTheme.colorScheme.onSurfaceVariant, style = CommerceType.body)
            }
        }
        Text(
            stringResource(R.string.order_reference, details.summary.id.value),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = CommerceType.label,
        )
    }
}

@Composable
private fun OrderRow(line: OrderLine) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProductImage(line.imageKey, Modifier.size(56.dp))
        Column(Modifier.weight(1f)) {
            Text(line.title, style = CommerceType.bodySmallStrong)
            VariantLabel(line.variantLabel)
            Text(
                stringResource(R.string.order_quantity, line.quantity),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = CommerceType.bodySmall,
            )
        }
        Text(formatMoney(line.lineTotal), style = CommerceType.bodySmallStrong)
    }
}

private fun formatDate(epochSeconds: Long): String =
    DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        .format(Instant.ofEpochSecond(epochSeconds).atZone(ZoneId.systemDefault()))
