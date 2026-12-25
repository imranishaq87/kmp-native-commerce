package dev.imranishaq.commerce.feature.checkout.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.KeyedCommand
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.checkout.api.CheckoutResult
import dev.imranishaq.commerce.feature.checkout.domain.CheckCheckoutStockUseCase
import dev.imranishaq.commerce.feature.checkout.domain.CheckoutDraftUseCase
import dev.imranishaq.commerce.feature.checkout.domain.CheckoutField
import dev.imranishaq.commerce.feature.checkout.domain.LoadCheckoutSummaryUseCase
import dev.imranishaq.commerce.feature.checkout.domain.PlaceOrderUseCase
import dev.imranishaq.commerce.feature.checkout.domain.checkoutFieldError
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.CheckoutSummary
import dev.imranishaq.commerce.feature.checkout.model.DeliveryAddress
import dev.imranishaq.commerce.feature.checkout.model.ShippingOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class FieldValue(
    val value: String = "",
    val status: FieldStatus = FieldStatus.Untouched,
)

data class CheckoutState(
    val name: FieldValue = FieldValue(),
    val street: FieldValue = FieldValue(),
    val city: FieldValue = FieldValue(),
    val postalCode: FieldValue = FieldValue(),
    val shippingId: String = "standard",
    val paymentMethodId: String = "mock-card",
    val summary: CheckoutSummary = CheckoutSummary(),
    val isPlacing: Boolean = false,
    val phase: ScreenPhase = ScreenPhase.Idle,
) {
    val shipping: ShippingOption? get() = summary.shippingOptions.firstOrNull { it.id == shippingId }
    val total: Money?
        get() {
            val subtotal = summary.subtotal ?: return null
            return shipping?.let { subtotal + it.price } ?: subtotal
        }
    val canSubmit: Boolean
        get() = !isPlacing && summary.lines.isNotEmpty() && !summary.hasStockProblem && shipping != null &&
            CheckoutField.entries.all { checkoutFieldError(it, field(it).value) == null }

    fun field(field: CheckoutField): FieldValue = when (field) {
        CheckoutField.Name -> name
        CheckoutField.Street -> street
        CheckoutField.City -> city
        CheckoutField.PostalCode -> postalCode
    }
}

sealed interface CheckoutIntent {
    data object Appear : CheckoutIntent
    data class SummaryLoaded(val summary: CheckoutSummary) : CheckoutIntent
    data class FieldChanged(val field: CheckoutField, val value: String) : CheckoutIntent
    data class ShippingSelected(val id: String) : CheckoutIntent
    data object Submit : CheckoutIntent
    data class Succeeded(val orderId: OrderId) : CheckoutIntent
    data class StockChanged(val summary: CheckoutSummary) : CheckoutIntent
    data class Failed(val error: AppError) : CheckoutIntent
}

sealed interface CheckoutEffect {
    data class OpenOrder(val id: OrderId) : CheckoutEffect
}

internal sealed interface CheckoutCommand {
    data object Load : CheckoutCommand
    data class Remember(val draft: CheckoutDraft) : CheckoutCommand, KeyedCommand {
        override val operationKey: String = "checkout.remember"
    }
    data class Place(val draft: CheckoutDraft) : CheckoutCommand
}

internal val checkoutReducer = Reducer<CheckoutState, CheckoutIntent, CheckoutCommand, CheckoutEffect> { state, intent ->
    when (intent) {
        CheckoutIntent.Appear -> ReduceResult(
            if (state.phase == ScreenPhase.Idle) state.copy(phase = ScreenPhase.Loading) else state,
            commands = listOf(CheckoutCommand.Load),
        )
        is CheckoutIntent.SummaryLoaded -> ReduceResult(
            state.copy(
                summary = intent.summary,
                phase = if (intent.summary.lines.isEmpty()) ScreenPhase.Empty else ScreenPhase.Content,
            ),
        )
        is CheckoutIntent.FieldChanged -> state.with(intent.field, intent.value).remembered()
        is CheckoutIntent.ShippingSelected -> state.copy(shippingId = intent.id).remembered()
        CheckoutIntent.Submit -> if (!state.canSubmit) {
            ReduceResult(state)
        } else {
            ReduceResult(state.copy(isPlacing = true), commands = listOf(CheckoutCommand.Place(state.draft())))
        }
        is CheckoutIntent.Succeeded -> ReduceResult(
            state.copy(isPlacing = false, phase = ScreenPhase.Content),
            effects = listOf(CheckoutEffect.OpenOrder(intent.orderId)),
        )
        is CheckoutIntent.StockChanged ->
            ReduceResult(state.copy(summary = intent.summary, isPlacing = false, phase = ScreenPhase.Content))
        is CheckoutIntent.Failed ->
            ReduceResult(state.copy(isPlacing = false, phase = ScreenPhase.Failed(intent.error)))
    }
}

private fun CheckoutState.remembered() =
    ReduceResult<CheckoutState, CheckoutCommand, CheckoutEffect>(this, listOf(CheckoutCommand.Remember(draft())))

/** Fills the form from [draft]. A field that was left empty stays untouched, so it shows no error. */
internal fun checkoutState(draft: CheckoutDraft?): CheckoutState {
    if (draft == null) return CheckoutState()
    val filled = mapOf(
        CheckoutField.Name to draft.address.name,
        CheckoutField.Street to draft.address.street,
        CheckoutField.City to draft.address.city,
        CheckoutField.PostalCode to draft.address.postalCode,
    ).filterValues { it.isNotEmpty() }
    val start = CheckoutState(shippingId = draft.shippingId, paymentMethodId = draft.paymentMethodId)
    return filled.entries.fold(start) { state, (field, value) -> state.with(field, value) }
}

private fun CheckoutState.with(field: CheckoutField, value: String): CheckoutState {
    val code = checkoutFieldError(field, value)
    val next = FieldValue(value, if (code == null) FieldStatus.Valid else FieldStatus.Invalid(code))
    return when (field) {
        CheckoutField.Name -> copy(name = next)
        CheckoutField.Street -> copy(street = next)
        CheckoutField.City -> copy(city = next)
        CheckoutField.PostalCode -> copy(postalCode = next)
    }
}

private fun CheckoutState.draft() = CheckoutDraft(
    address = DeliveryAddress(name.value, street.value, city.value, postalCode.value),
    shippingId = shippingId,
    paymentMethodId = paymentMethodId,
)

class CheckoutStore(
    loadSummary: LoadCheckoutSummaryUseCase,
    checkStock: CheckCheckoutStockUseCase,
    placeOrder: PlaceOrderUseCase,
    draft: CheckoutDraftUseCase,
) : Store<CheckoutState, CheckoutIntent, CheckoutEffect> {
    private val store = MviStore(
        initialState = checkoutState(draft()),
        reducer = checkoutReducer,
        commandHandler = { command, dispatch ->
            when (command) {
                CheckoutCommand.Load -> {
                    val summary = loadSummary()
                    dispatch(CheckoutIntent.SummaryLoaded(summary))
                    if (summary.lines.isNotEmpty()) dispatch(CheckoutIntent.SummaryLoaded(checkStock(summary)))
                }
                is CheckoutCommand.Remember -> draft.remember(command.draft)
                is CheckoutCommand.Place -> when (val result = placeOrder(command.draft)) {
                    is CheckoutResult.Ok -> dispatch(CheckoutIntent.Succeeded(result.order.id))
                    is CheckoutResult.StockChanged -> dispatch(CheckoutIntent.StockChanged(result.summary))
                    is CheckoutResult.Err -> dispatch(CheckoutIntent.Failed(result.error))
                }
            }
        },
    )

    override val state: StateFlow<CheckoutState> = store.state
    override val effects: Flow<CheckoutEffect> = store.effects
    override fun dispatch(intent: CheckoutIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
