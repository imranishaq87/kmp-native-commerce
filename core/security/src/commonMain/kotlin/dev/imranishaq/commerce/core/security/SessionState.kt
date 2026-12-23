package dev.imranishaq.commerce.core.security

/**
 * Session visible to the shell. The access token is not part of this state.
 * Expiry is a client hint. A 401 still expires the session even before [Authenticated.expiresAtEpochSeconds].
 */
sealed interface SessionState {
    data object Restoring : SessionState

    data object Anonymous : SessionState

    data class Authenticated(val expiresAtEpochSeconds: Long) : SessionState

    data object Expired : SessionState
}

object SessionPolicy {
    fun fromToken(token: StoredToken?, nowEpochSeconds: Long): SessionState {
        if (token == null) return SessionState.Anonymous
        if (nowEpochSeconds >= token.expiresAtEpochSeconds) return SessionState.Expired
        return SessionState.Authenticated(token.expiresAtEpochSeconds)
    }

    suspend fun onUnauthorized(store: SecureTokenStore) {
        store.clear()
    }
}
