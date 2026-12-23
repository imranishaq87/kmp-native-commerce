package dev.imranishaq.commerce.feature.cart.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.cart.api.CartRepository
import dev.imranishaq.commerce.feature.cart.model.Cart
import dev.imranishaq.commerce.feature.cart.model.CartLine
import dev.imranishaq.commerce.feature.cart.model.CartProductSnapshot
import dev.imranishaq.commerce.feature.cart.model.add
import dev.imranishaq.commerce.feature.cart.model.changeQuantity
import org.koin.core.module.Module
import org.koin.dsl.module

internal class CartRepositoryImpl(
    private val database: CommerceDatabase,
) : CartRepository {
    override suspend fun cart(): Cart = Cart(
        database.commerceQueries.selectCart().executeAsList().map { row ->
            CartLine(
                snapshot = CartProductSnapshot(ProductId(row.productId), row.title, Money(row.priceMinor, row.currency)),
                quantity = row.quantity.toInt(),
            )
        },
    )

    override suspend fun add(snapshot: CartProductSnapshot): Cart {
        val next = cart().add(snapshot)
        persist(next)
        return next
    }

    override suspend fun changeQuantity(id: ProductId, quantity: Int): Cart {
        val next = cart().changeQuantity(id, quantity)
        persist(next)
        return next
    }

    override suspend fun clear() {
        database.commerceQueries.clearCart()
    }

    private fun persist(cart: Cart) {
        database.commerceQueries.clearCart()
        cart.lines.forEach { line ->
            database.commerceQueries.upsertCart(
                line.snapshot.id.value,
                line.snapshot.title,
                line.snapshot.price.minor,
                line.snapshot.price.currency,
                line.quantity.toLong(),
            )
        }
    }
}

fun cartDataModule(): Module = module {
    single<CartRepository> { CartRepositoryImpl(get()) }
}
