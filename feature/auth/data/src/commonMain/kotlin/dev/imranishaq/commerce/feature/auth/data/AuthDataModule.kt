package dev.imranishaq.commerce.feature.auth.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.core.security.SessionController
import dev.imranishaq.commerce.feature.auth.api.AuthRepository
import org.koin.core.module.Module
import org.koin.dsl.module

fun authDataModule(scenario: MockScenario = MockScenario.Success): Module = module {
    single<AuthRepository> {
        AuthRepositoryImpl(
            api = MockAuthApi(scenario),
            session = get(),
            database = get<CommerceDatabase>(),
            clock = get<EpochClock>(),
        )
    }
}
