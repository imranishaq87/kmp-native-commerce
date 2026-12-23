package dev.imranishaq.commerce.feature.checkout.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.checkout.api.CheckoutResult
import dev.imranishaq.commerce.feature.checkout.domain.LoadCheckoutAvailabilityUseCase
import dev.imranishaq.commerce.feature.checkout.domain.PlaceOrderUseCase
import dev.imranishaq.commerce.feature.checkout.domain.addressError
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class CheckoutState(
    val address: String = "",
    val addressStatus: FieldStatus = FieldStatus.Untouched,
    val shippingId: String = "standard",
    val paymentMethodId: String = "mock-card",
    val itemCount: Int = 0,
    val phase: ScreenPhase = ScreenPhase.Idle,
    val canSubmit: Boolean = false,
)

sealed interface CheckoutIntent {
    data object Appear : CheckoutIntent
    data class Availability(val itemCount: Int) : CheckoutIntent
    data class AddressChanged(val value: String) : CheckoutIntent
    data object Submit : CheckoutIntent
    data class Succeeded(val orderId: OrderId) : CheckoutIntent
    data class Failed(val error: AppError) : CheckoutIntent
}

sealed interface CheckoutEffect {
    data class OpenOrder(val id: OrderId) : CheckoutEffect
}

internal sealed interface CheckoutCommand {
    data object Load : CheckoutCommand
    data class Place(val draft: CheckoutDraft) : CheckoutCommand
}

internal val checkoutReducer = Reducer<CheckoutState, CheckoutIntent, CheckoutCommand, CheckoutEffect> { state, intent ->
    when (intent) {
        CheckoutIntent.Appear -> ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(CheckoutCommand.Load))
        is CheckoutIntent.Availability -> ReduceResult(
            state.copy(
                itemCount = intent.itemCount,
                phase = if (intent.itemCount == 0) ScreenPhase.Empty else ScreenPhase.Content,
                canSubmit = intent.itemCount > 0 && addressError(state.address) == null,
            ),
        )
        is CheckoutIntent.AddressChanged -> {
            val code = addressError(intent.value)
            ReduceResult(
                state.copy(
                    address = intent.value,
                    addressStatus = if (code == null) FieldStatus.Valid else FieldStatus.Invalid(code),
                    canSubmit = state.itemCount > 0 && code == null && state.phase != ScreenPhase.Loading,
                ),
            )
        }
        CheckoutIntent.Submit -> {
            if (state.phase == ScreenPhase.Loading || !state.canSubmit) ReduceResult(state)
            else ReduceResult(
                state.copy(phase = ScreenPhase.Loading, canSubmit = false),
                commands = listOf(
                    CheckoutCommand.Place(CheckoutDraft(state.address, state.shippingId, state.paymentMethodId)),
                ),
            )
        }
        is CheckoutIntent.Succeeded -> ReduceResult(
            state.copy(phase = ScreenPhase.Content),
            effects = listOf(CheckoutEffect.OpenOrder(intent.orderId)),
        )
        is CheckoutIntent.Failed -> ReduceResult(state.copy(phase = ScreenPhase.Failed(intent.error), canSubmit = state.itemCount > 0))
    }
}

class CheckoutStore(
    availability: LoadCheckoutAvailabilityUseCase,
    placeOrder: PlaceOrderUseCase,
) : Store<CheckoutState, CheckoutIntent, CheckoutEffect> {
    private val store = MviStore(
        initialState = CheckoutState(),
        reducer = checkoutReducer,
        commandHandler = { command, dispatch ->
            when (command) {
                CheckoutCommand.Load -> dispatch(CheckoutIntent.Availability(availability()))
                is CheckoutCommand.Place -> try {
                    when (val result = placeOrder(command.draft)) {
                        is CheckoutResult.Ok -> dispatch(CheckoutIntent.Succeeded(result.order.id))
                        is CheckoutResult.Err -> dispatch(CheckoutIntent.Failed(result.error))
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                }
            }
        },
    )

    override val state: StateFlow<CheckoutState> = store.state
    override val effects: Flow<CheckoutEffect> = store.effects
    override fun dispatch(intent: CheckoutIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
