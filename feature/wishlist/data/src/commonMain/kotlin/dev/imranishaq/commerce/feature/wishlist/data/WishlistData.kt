package dev.imranishaq.commerce.feature.wishlist.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.Money
import dev.imranishaq.commerce.core.model.ProductId
import dev.imranishaq.commerce.feature.wishlist.api.WishlistRepository
import dev.imranishaq.commerce.feature.wishlist.model.WishlistSnapshot
import org.koin.core.module.Module
import org.koin.dsl.module

internal class WishlistRepositoryImpl(
    private val database: CommerceDatabase,
) : WishlistRepository {
    override suspend fun items(): List<WishlistSnapshot> =
        database.commerceQueries.selectWishlist().executeAsList().map {
            WishlistSnapshot(ProductId(it.productId), it.title, Money(it.priceMinor, it.currency))
        }

    override suspend fun toggle(snapshot: WishlistSnapshot): List<WishlistSnapshot> {
        if (contains(snapshot.id)) {
            database.commerceQueries.deleteWishlist(snapshot.id.value)
        } else {
            database.commerceQueries.upsertWishlist(
                snapshot.id.value,
                snapshot.title,
                snapshot.price.minor,
                snapshot.price.currency,
            )
        }
        return items()
    }

    override suspend fun contains(id: ProductId): Boolean =
        items().any { it.id == id }
}

fun wishlistDataModule(): Module = module {
    single<WishlistRepository> { WishlistRepositoryImpl(get()) }
}
