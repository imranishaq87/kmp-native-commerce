package dev.imranishaq.commerce.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val KEY_ALIAS = "commerce.token"
private const val PREFS = "commerce.secure"
private const val BLOB = "token.blob"
private const val EXPIRY = "token.expiry"

class PlatformSecureTokenStore(
    context: Context,
) : SecureTokenStore {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override suspend fun save(token: String, expiresAtEpochSeconds: Long) = withContext(Dispatchers.IO) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(token.encodeToByteArray())
        val blob = Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
        prefs.edit().putString(BLOB, blob).putLong(EXPIRY, expiresAtEpochSeconds).apply()
    }

    override suspend fun read(): StoredToken? = withContext(Dispatchers.IO) {
        val blob = prefs.getString(BLOB, null) ?: return@withContext null
        val expiry = prefs.getLong(EXPIRY, 0L)
        val packed = Base64.decode(blob, Base64.NO_WRAP)
        if (packed.size <= 12) return@withContext null
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, packed.copyOfRange(0, 12)))
        val token = cipher.doFinal(packed.copyOfRange(12, packed.size)).decodeToString()
        StoredToken(token, expiry)
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        prefs.edit().clear().apply()
    }
}

private fun secretKey(): SecretKey {
    val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    if (existing != null) return existing
    val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
    generator.init(
        KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build(),
    )
    return generator.generateKey()
}
