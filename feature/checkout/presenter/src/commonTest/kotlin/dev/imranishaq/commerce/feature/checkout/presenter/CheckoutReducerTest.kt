package dev.imranishaq.commerce.feature.checkout.presenter

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.StockProblem
import dev.imranishaq.commerce.core.model.VariantId
import dev.imranishaq.commerce.core.mvi.FieldStatus
import dev.imranishaq.commerce.feature.checkout.domain.CheckoutField
import dev.imranishaq.commerce.feature.checkout.model.CheckoutLine
import dev.imranishaq.commerce.feature.checkout.model.CheckoutSummary
import dev.imranishaq.commerce.feature.checkout.model.ShippingOption
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CheckoutReducerTest {
    private val summary = CheckoutSummary(
        lines = listOf(CheckoutLine(VariantId("mug-sage"), "Mug", "Sage", "mug", 2, Money(3600, "USD"))),
        subtotal = Money(3600, "USD"),
        shippingOptions = listOf(
            ShippingOption("standard", Money(0, "USD"), 3, 5),
            ShippingOption("express", Money(1200, "USD"), 1, 2),
        ),
    )

    private fun CheckoutState.after(vararg intents: CheckoutIntent) =
        intents.fold(this) { state, intent -> checkoutReducer.reduce(state, intent).state }

    private val ready = CheckoutState().after(
        CheckoutIntent.SummaryLoaded(summary),
        CheckoutIntent.FieldChanged(CheckoutField.Name, "Sam Lee"),
        CheckoutIntent.FieldChanged(CheckoutField.Street, "12 Main Street"),
        CheckoutIntent.FieldChanged(CheckoutField.City, "Leeds"),
        CheckoutIntent.FieldChanged(CheckoutField.PostalCode, "LS1 4AP"),
    )

    @Test
    fun `an empty cart cannot be submitted`() {
        assertFalse(ready.after(CheckoutIntent.SummaryLoaded(CheckoutSummary())).canSubmit)
    }

    @Test
    fun `a short field reports its code and blocks submit`() {
        val state = ready.after(CheckoutIntent.FieldChanged(CheckoutField.City, "L"))
        assertEquals(FieldStatus.Invalid("city.tooShort"), state.city.status)
        assertFalse(state.canSubmit)
    }

    @Test
    fun `express delivery is added to the total`() {
        assertEquals(3600, ready.total?.minor)
        assertEquals(4800, ready.after(CheckoutIntent.ShippingSelected("express")).total?.minor)
    }

    @Test
    fun `second submit while placing emits no command`() {
        val first = checkoutReducer.reduce(ready, CheckoutIntent.Submit)
        val place = assertIs<CheckoutCommand.Place>(first.commands.single())
        assertEquals("Sam Lee\n12 Main Street\nLeeds LS1 4AP", place.draft.address.lines())
        assertTrue(checkoutReducer.reduce(first.state, CheckoutIntent.Submit).commands.isEmpty())
    }

    @Test
    fun `an order refused for stock marks the line and blocks submit`() {
        val short = summary.copy(lines = summary.lines.map { it.copy(stockProblem = StockProblem.OnlyLeft(1)) })
        val refused = ready.after(CheckoutIntent.Submit, CheckoutIntent.StockChanged(short))
        assertEquals(StockProblem.OnlyLeft(1), refused.summary.lines.single().stockProblem)
        assertFalse(refused.isPlacing)
        assertFalse(refused.canSubmit)
        assertEquals("Leeds", refused.city.value)
    }

    @Test
    fun `a reopened checkout has the remembered address and delivery`() {
        val change = checkoutReducer.reduce(ready, CheckoutIntent.ShippingSelected("express"))
        val remembered = assertIs<CheckoutCommand.Remember>(change.commands.single()).draft
        val reopened = checkoutState(remembered).after(CheckoutIntent.SummaryLoaded(summary))
        assertEquals(change.state, reopened)
        assertTrue(reopened.canSubmit)
    }

    @Test
    fun `an unfinished form reopens without errors on empty fields`() {
        val change = checkoutReducer.reduce(CheckoutState(), CheckoutIntent.FieldChanged(CheckoutField.Name, "Sam Lee"))
        val reopened = checkoutState(assertIs<CheckoutCommand.Remember>(change.commands.single()).draft)
        assertEquals("Sam Lee", reopened.name.value)
        assertEquals(FieldStatus.Untouched, reopened.city.status)
    }

    @Test
    fun `a failed order can be retried by the shopper`() {
        val failed = ready.after(CheckoutIntent.Submit, CheckoutIntent.Failed(AppError.Timeout))
        assertTrue(failed.canSubmit)
    }
}
