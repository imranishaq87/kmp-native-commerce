package dev.imranishaq.commerce.core.security

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** In-memory fake for tests. It is not a production store and does not encrypt. */
class InMemorySecureTokenStore : SecureTokenStore {
    private val mutex = Mutex()
    private var stored: StoredToken? = null

    override suspend fun save(token: String, expiresAtEpochSeconds: Long) {
        mutex.withLock {
            stored = StoredToken(token, expiresAtEpochSeconds)
        }
    }

    override suspend fun read(): StoredToken? = mutex.withLock { stored }

    override suspend fun clear() {
        mutex.withLock { stored = null }
    }
}
