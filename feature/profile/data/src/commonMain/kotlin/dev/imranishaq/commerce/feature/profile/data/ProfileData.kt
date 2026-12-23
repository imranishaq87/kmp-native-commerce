package dev.imranishaq.commerce.feature.profile.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.feature.profile.api.ProfileRepository
import dev.imranishaq.commerce.feature.profile.model.Profile
import org.koin.core.module.Module
import org.koin.dsl.module

internal class ProfileRepositoryImpl(
    private val database: CommerceDatabase,
) : ProfileRepository {
    override suspend fun profile(): Profile? =
        database.commerceQueries.selectProfile().executeAsOneOrNull()?.let { Profile(it.name, it.email) }

    override suspend fun updateName(name: String): Profile? {
        val current = database.commerceQueries.selectProfile().executeAsOneOrNull() ?: return null
        database.commerceQueries.upsertProfile(current.userId, name.trim(), current.email)
        return Profile(name.trim(), current.email)
    }
}

fun profileDataModule(): Module = module {
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }
}
