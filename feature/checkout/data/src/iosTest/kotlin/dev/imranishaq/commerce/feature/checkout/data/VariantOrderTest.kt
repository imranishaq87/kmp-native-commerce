package dev.imranishaq.commerce.feature.checkout.data

import app.cash.sqldelight.driver.native.inMemoryDriver
import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.feature.checkout.api.CheckoutResult
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.DeliveryAddress
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** Runs on iOS because the native driver is the only SQLite driver the shared tests can open. */
class VariantOrderTest {
    @Test
    fun `two variants of one product become two order lines`() = runTest {
        val database = CommerceDatabase(inMemoryDriver(CommerceDatabase.Schema))
        val queries = database.commerceQueries
        queries.upsertCart("sku-11-ink-standard", "sku-11", "Tote", "Ink · Standard", 3400, "USD", 1, "tote_ink")
        queries.upsertCart("sku-11-natural-large", "sku-11", "Tote", "Natural · Large", 4200, "USD", 2, "tote_natural")
        val repository = CheckoutRepositoryImpl(database, EpochClock { 7 }, MockScenario.Success)

        val summary = repository.summary()
        assertEquals(listOf("Ink · Standard", "Natural · Large"), summary.lines.map { it.variantLabel })
        assertEquals(11800, summary.subtotal?.minor)

        val address = DeliveryAddress("Sam Lee", "12 Main Street", "Leeds", "LS1 4AP")
        val result = repository.placeOrder(CheckoutDraft(address, "standard", "mock-card"))
        val order = assertIs<CheckoutResult.Ok>(result).order
        assertEquals(11800, order.total.minor)
        val lines = queries.selectOrderLines(order.id.value).executeAsList()
        assertEquals(
            listOf("sku-11-ink-standard" to 1L, "sku-11-natural-large" to 2L),
            lines.map { it.variantId to it.quantity },
        )
        assertEquals(0, queries.selectCart().executeAsList().size)
    }
}
