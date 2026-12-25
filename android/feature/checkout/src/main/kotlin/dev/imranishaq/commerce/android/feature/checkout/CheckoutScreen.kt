package dev.imranishaq.commerce.android.feature.checkout

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.imranishaq.commerce.android.designsystem.BottomActions
import dev.imranishaq.commerce.android.designsystem.CommerceIcon
import dev.imranishaq.commerce.android.designsystem.CommerceSpace
import dev.imranishaq.commerce.android.designsystem.CommerceTextField
import dev.imranishaq.commerce.android.designsystem.CommerceTopBar
import dev.imranishaq.commerce.android.designsystem.CommerceType
import dev.imranishaq.commerce.android.designsystem.MessageView
import dev.imranishaq.commerce.android.designsystem.PrimaryButton
import dev.imranishaq.commerce.android.designsystem.ProductImage
import dev.imranishaq.commerce.android.designsystem.R as DsR
import dev.imranishaq.commerce.android.designsystem.SectionCard
import dev.imranishaq.commerce.android.designsystem.StockNote
import dev.imranishaq.commerce.android.designsystem.SummaryRow
import dev.imranishaq.commerce.android.designsystem.VariantLabel
import dev.imranishaq.commerce.android.designsystem.errorText
import dev.imranishaq.commerce.android.designsystem.formatMoney
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.feature.checkout.domain.CheckoutField
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutEffect
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutIntent
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutState
import dev.imranishaq.commerce.feature.checkout.presenter.CheckoutStore

class CheckoutViewModel : ViewModel() {
    val store: CheckoutStore = CommerceBootstrap.checkoutStore()
    override fun onCleared() = store.close()
}

@Composable
fun CheckoutRoute(onBack: () -> Unit, onPlaced: (OrderId) -> Unit, viewModel: CheckoutViewModel = viewModel()) {
    val store = viewModel.store
    val state by store.state.collectAsStateWithLifecycle()
    LaunchedEffect(store) {
        store.dispatch(CheckoutIntent.Appear)
        store.effects.collect { if (it is CheckoutEffect.OpenOrder) onPlaced(it.id) }
    }
    Scaffold(
        topBar = { CommerceTopBar(stringResource(R.string.checkout_title), onBack) },
        bottomBar = {
            if (state.phase != ScreenPhase.Empty) PlaceOrderBar(state) { store.dispatch(CheckoutIntent.Submit) }
        },
        modifier = Modifier.imePadding(),
    ) { padding ->
        if (state.phase == ScreenPhase.Empty) {
            MessageView(
                DsR.drawable.ic_bag,
                stringResource(R.string.checkout_empty_title),
                stringResource(R.string.checkout_empty_body),
                Modifier.padding(padding),
            )
        } else {
            Column(
                Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(CommerceSpace.lg),
                verticalArrangement = Arrangement.spacedBy(CommerceSpace.lg),
            ) {
                AddressSection(state, store::dispatch)
                ShippingSection(state) { store.dispatch(CheckoutIntent.ShippingSelected(it)) }
                PaymentSection()
                SummarySection(state)
            }
        }
    }
}

@Composable
private fun AddressSection(state: CheckoutState, dispatch: (CheckoutIntent) -> Unit) {
    SectionCard {
        SectionTitle(DsR.drawable.ic_pin, stringResource(R.string.checkout_address))
        AddressField(R.string.field_name, state, CheckoutField.Name, dispatch)
        AddressField(R.string.field_street, state, CheckoutField.Street, dispatch)
        Row(horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md)) {
            AddressField(R.string.field_city, state, CheckoutField.City, dispatch, Modifier.weight(1f))
            AddressField(R.string.field_postal_code, state, CheckoutField.PostalCode, dispatch, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AddressField(
    @StringRes label: Int,
    state: CheckoutState,
    field: CheckoutField,
    dispatch: (CheckoutIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = state.field(field)
    CommerceTextField(
        stringResource(label),
        current.value,
        { dispatch(CheckoutIntent.FieldChanged(field, it)) },
        modifier,
        errorCode = (current.status as? FieldStatus.Invalid)?.code,
    )
}

@Composable
private fun ShippingSection(state: CheckoutState, onSelect: (String) -> Unit) {
    SectionCard {
        SectionTitle(DsR.drawable.ic_truck, stringResource(R.string.checkout_delivery))
        state.summary.shippingOptions.forEach { option ->
            val selected = option.id == state.shippingId
            val outline = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            Surface(
                Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton) { onSelect(option.id) },
                MaterialTheme.shapes.medium,
                border = BorderStroke(if (selected) 2.dp else 1.dp, outline),
            ) {
                Row(
                    Modifier.padding(CommerceSpace.md),
                    Arrangement.spacedBy(CommerceSpace.sm),
                    Alignment.CenterVertically,
                ) {
                    RadioButton(selected, onClick = null)
                    Column(Modifier.weight(1f)) {
                        val name = if (option.id == "express") R.string.delivery_express else R.string.delivery_standard
                        Text(stringResource(name), style = CommerceType.bodyStrong)
                        Text(
                            stringResource(R.string.delivery_days, option.minDays, option.maxDays),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = CommerceType.bodySmall,
                        )
                    }
                    Text(shippingPrice(option.price), style = CommerceType.bodyStrong)
                }
            }
        }
    }
}

@Composable
private fun PaymentSection() {
    SectionCard {
        SectionTitle(DsR.drawable.ic_card, stringResource(R.string.checkout_payment))
        Text(stringResource(R.string.payment_fixture), style = CommerceType.body)
        Text(
            stringResource(R.string.payment_fixture_note),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = CommerceType.bodySmall,
        )
    }
}

@Composable
private fun SummarySection(state: CheckoutState) {
    SectionCard {
        SectionTitle(DsR.drawable.ic_bag, stringResource(R.string.checkout_summary))
        state.summary.lines.forEach { line ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(CommerceSpace.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProductImage(line.imageKey, Modifier.size(48.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.summary_line, line.quantity, line.title),
                        style = CommerceType.bodySmallStrong,
                    )
                    VariantLabel(line.variantLabel)
                    StockNote(line.stockProblem)
                }
                Text(formatMoney(line.lineTotal), style = CommerceType.bodySmallStrong)
            }
        }
        HorizontalDivider()
        state.summary.subtotal?.let { SummaryRow(stringResource(R.string.summary_subtotal), formatMoney(it)) }
        state.shipping?.let { SummaryRow(stringResource(R.string.checkout_delivery), shippingPrice(it.price)) }
    }
}

@Composable
private fun PlaceOrderBar(state: CheckoutState, onSubmit: () -> Unit) {
    BottomActions(clearsNavigationBar = true) {
        (state.phase as? ScreenPhase.Failed)?.let {
            Text(errorText(it.error), color = MaterialTheme.colorScheme.error, style = CommerceType.bodySmall)
        }
        if (state.summary.hasStockProblem) {
            Text(
                stringResource(R.string.checkout_stock_problem),
                color = MaterialTheme.colorScheme.error,
                style = CommerceType.bodySmall,
            )
        }
        state.total?.let {
            SummaryRow(stringResource(R.string.summary_total), formatMoney(it), CommerceType.bodyStrong)
        }
        PrimaryButton(
            stringResource(R.string.checkout_place),
            onSubmit,
            Modifier.fillMaxWidth(),
            enabled = state.canSubmit,
            loading = state.isPlacing,
        )
    }
}

@Composable
private fun SectionTitle(@DrawableRes icon: Int, title: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(CommerceSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CommerceIcon(icon, tint = MaterialTheme.colorScheme.primary)
        Text(title, style = CommerceType.title)
    }
}

@Composable
private fun shippingPrice(price: Money): String =
    if (price.minor == 0L) stringResource(R.string.delivery_free) else formatMoney(price)
