package dev.imranishaq.commerce.feature.orders.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.OrderId
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.orders.api.OrdersRepository
import dev.imranishaq.commerce.feature.orders.model.OrderDetails
import dev.imranishaq.commerce.feature.orders.model.OrderLine
import dev.imranishaq.commerce.feature.orders.model.OrderSummary
import org.koin.core.module.Module
import org.koin.dsl.module

internal class OrdersRepositoryImpl(
    private val database: CommerceDatabase,
) : OrdersRepository {
    override suspend fun orders(): List<OrderSummary> =
        database.commerceQueries.selectOrders().executeAsList().map {
            OrderSummary(OrderId(it.id), Money(it.totalMinor, it.currency), it.placedAtEpochSeconds)
        }

    override suspend fun order(id: OrderId): OrderDetails? {
        val row = database.commerceQueries.selectOrder(id.value).executeAsOneOrNull() ?: return null
        val lines = database.commerceQueries.selectOrderLines(id.value).executeAsList().map {
            OrderLine(ProductId(it.productId), it.title, Money(it.priceMinor, it.currency), it.quantity.toInt())
        }
        return OrderDetails(
            summary = OrderSummary(OrderId(row.id), Money(row.totalMinor, row.currency), row.placedAtEpochSeconds),
            lines = lines,
        )
    }
}

fun ordersDataModule(): Module = module {
    single<OrdersRepository> { OrdersRepositoryImpl(get()) }
}
