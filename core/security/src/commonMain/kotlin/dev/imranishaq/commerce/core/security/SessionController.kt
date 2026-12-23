package dev.imranishaq.commerce.core.security

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionController(
    private val store: SecureTokenStore,
    private val nowEpochSeconds: () -> Long,
) {
    private val mutable = MutableStateFlow<SessionState>(SessionState.Restoring)
    val state: StateFlow<SessionState> = mutable.asStateFlow()

    suspend fun restore() {
        mutable.value = try {
            SessionPolicy.fromToken(store.read(), nowEpochSeconds())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            SessionState.Anonymous
        }
    }

    fun finishRestore() {
        if (mutable.value is SessionState.Restoring) {
            mutable.value = SessionState.Anonymous
        }
    }

    suspend fun authenticate(token: String, expiresAtEpochSeconds: Long) {
        store.save(token, expiresAtEpochSeconds)
        mutable.value = SessionState.Authenticated(expiresAtEpochSeconds)
    }

    suspend fun logout() {
        store.clear()
        mutable.value = SessionState.Anonymous
    }

    suspend fun expire() {
        SessionPolicy.onUnauthorized(store)
        mutable.value = SessionState.Expired
    }
}

fun interface EpochClock {
    fun nowEpochSeconds(): Long
}
