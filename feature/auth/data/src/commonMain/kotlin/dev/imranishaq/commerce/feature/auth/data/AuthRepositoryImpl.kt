package dev.imranishaq.commerce.feature.auth.data

import dev.imranishaq.commerce.core.database.CommerceDatabase
import dev.imranishaq.commerce.core.model.UserId
import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.security.EpochClock
import dev.imranishaq.commerce.core.security.SessionController
import dev.imranishaq.commerce.core.security.SessionState
import dev.imranishaq.commerce.feature.auth.api.AuthRepository
import dev.imranishaq.commerce.feature.auth.api.AuthResult
import dev.imranishaq.commerce.feature.auth.model.AuthSession
import dev.imranishaq.commerce.feature.auth.model.AuthUser

internal class AuthRepositoryImpl(
    private val api: MockAuthApi,
    private val session: SessionController,
    private val database: CommerceDatabase,
    private val clock: EpochClock,
) : AuthRepository {
    override suspend fun login(email: String, password: String): AuthResult =
        complete(api.login(LoginRequestDto(email.trim(), password)), email.trim(), keepSavedName = true)

    override suspend fun signup(name: String, email: String, password: String): AuthResult =
        complete(api.signup(SignupRequestDto(name, email.trim(), password)), email.trim(), keepSavedName = false)

    override suspend fun logout() {
        session.logout()
    }

    override suspend fun restore(): AuthSession? {
        session.restore()
        val current = session.state.value
        if (current !is SessionState.Authenticated) return null
        val profile = database.commerceQueries.selectProfile().executeAsOneOrNull() ?: return null
        return AuthSession(
            user = AuthUser(UserId(profile.userId), profile.name, profile.email),
            expiresAtEpochSeconds = current.expiresAtEpochSeconds,
        )
    }

    private suspend fun complete(
        result: ApiResult<AuthResponseDto>,
        email: String,
        keepSavedName: Boolean,
    ): AuthResult =
        when (result) {
            is ApiResult.Failure -> AuthResult.Err(result.error)
            is ApiResult.Success -> {
                val expires = clock.nowEpochSeconds() + result.value.expiresInSeconds
                val previous = database.commerceQueries.selectProfile().executeAsOneOrNull()
                val sameShopper = previous?.email.equals(email, ignoreCase = true)
                if (previous != null && !sameShopper) {
                    database.commerceQueries.clearCart()
                    database.commerceQueries.clearWishlist()
                    database.commerceQueries.clearOrderLines()
                    database.commerceQueries.clearOrders()
                }
                val savedName = previous?.name?.takeIf { sameShopper && keepSavedName }
                val name = savedName ?: result.value.displayName
                session.authenticate(result.value.accessToken, expires)
                database.commerceQueries.upsertProfile(
                    result.value.userId,
                    name,
                    email,
                )
                AuthResult.Ok(
                    AuthSession(
                        user = AuthUser(UserId(result.value.userId), name, email),
                        expiresAtEpochSeconds = expires,
                    ),
                )
            }
        }
}
