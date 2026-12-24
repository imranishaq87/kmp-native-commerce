package dev.imranishaq.commerce.feature.checkout.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.HttpStatusException
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.network.MockScenarioFixture
import dev.imranishaq.commerce.core.network.runApiCall
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.feature.checkout.api.CheckoutRepository
import dev.imranishaq.commerce.feature.checkout.api.CheckoutResult
import dev.imranishaq.commerce.feature.checkout.model.CheckoutDraft
import dev.imranishaq.commerce.feature.checkout.model.CheckoutLine
import dev.imranishaq.commerce.feature.checkout.model.CheckoutSummary
import dev.imranishaq.commerce.feature.checkout.model.PlacedOrder
import dev.imranishaq.commerce.feature.checkout.model.ShippingOption
import org.koin.core.module.Module
import org.koin.dsl.module

internal class CheckoutRepositoryImpl(
    private val database: CommerceDatabase,
    private val clock: EpochClock,
    private val scenario: MockScenario,
) : CheckoutRepository {
    private val queries = database.commerceQueries

    override suspend fun summary(): CheckoutSummary {
        val rows = queries.selectCart().executeAsList()
        val currency = rows.firstOrNull()?.currency ?: return CheckoutSummary()
        return CheckoutSummary(
            lines = rows.map {
                val quantity = it.quantity.toInt()
                val lineTotal = Money(it.priceMinor, it.currency).times(quantity)
                CheckoutLine(it.title, it.variantLabel, it.imageKey, quantity, lineTotal)
            },
            subtotal = Money(rows.sumOf { it.priceMinor * it.quantity }, currency),
            shippingOptions = fixtureShipping(currency),
        )
    }

    override suspend fun placeOrder(draft: CheckoutDraft): CheckoutResult {
        val lines = queries.selectCart().executeAsList()
        if (lines.isEmpty()) return CheckoutResult.Err(AppError.Unexpected)
        val currency = lines.first().currency
        val shipping = fixtureShipping(currency).firstOrNull { it.id == draft.shippingId }
            ?: return CheckoutResult.Err(AppError.Unexpected)
        val total = lines.sumOf { it.priceMinor * it.quantity } + shipping.price.minor
        val fixture = MockScenarioFixture(
            scenario = scenario,
            successBody = """{"ok":true}""",
            emptyBody = """{"ok":true}""",
            validationBody = """{"fields":[{"field":"street","code":"street.tooShort"}]}""",
        )
        val remote = runApiCall(retryReads = false) {
            val response = fixture.execute()
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            response.body
        }
        if (remote is ApiResult.Failure) return CheckoutResult.Err(remote.error)
        val now = clock.nowEpochSeconds()
        val orderId = "order-$now"
        database.transaction {
            queries.insertOrder(orderId, total, currency, now, draft.address.lines(), shipping.price.minor)
            lines.forEach { line ->
                queries.insertOrderLine(
                    orderId,
                    line.variantId,
                    line.productId,
                    line.title,
                    line.variantLabel,
                    line.priceMinor,
                    line.currency,
                    line.quantity,
                    line.imageKey,
                )
            }
            queries.clearCart()
        }
        return CheckoutResult.Ok(PlacedOrder(OrderId(orderId), Money(total, currency)))
    }
}

private fun fixtureShipping(currency: String) = listOf(
    ShippingOption("standard", Money(0, currency), minDays = 3, maxDays = 5),
    ShippingOption("express", Money(1200, currency), minDays = 1, maxDays = 2),
)

fun checkoutDataModule(scenario: MockScenario = MockScenario.Success): Module = module {
    single<CheckoutRepository> {
        CheckoutRepositoryImpl(get(), get<dev.imranishaq.commerce.core.security.EpochClock>(), scenario)
    }
}
