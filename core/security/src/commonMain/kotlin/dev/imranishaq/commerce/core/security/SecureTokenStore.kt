package dev.imranishaq.commerce.core.security

/**
 * Token persistence boundary. Android Keystore and iOS Keychain implementations
 * are added with the auth slice. Callers must not log [StoredToken.value].
 */
interface SecureTokenStore {
    suspend fun save(token: String, expiresAtEpochSeconds: Long)

    suspend fun read(): StoredToken?

    suspend fun clear()
}

/**
 * Persisted access token. [toString] omits the raw value so an accidental log
 * cannot print the credential.
 */
data class StoredToken(
    val value: String,
    val expiresAtEpochSeconds: Long,
) {
    override fun toString(): String = "StoredToken(expiresAtEpochSeconds=$expiresAtEpochSeconds)"
}
