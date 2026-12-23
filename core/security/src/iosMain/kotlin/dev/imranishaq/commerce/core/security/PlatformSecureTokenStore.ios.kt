package dev.imranishaq.commerce.core.security

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFTypeRefVar
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleWhenUnlockedThisDeviceOnly
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

private const val SERVICE = "dev.imranishaq.commerce"
private const val ACCOUNT = "access-token"

@OptIn(ExperimentalForeignApi::class)
class PlatformSecureTokenStore : SecureTokenStore {
    override suspend fun save(token: String, expiresAtEpochSeconds: Long) = withContext(Dispatchers.Default) {
        clearBlocking()
        val payload = "$expiresAtEpochSeconds|$token"
        val data = (payload as NSString).dataUsingEncoding(NSUTF8StringEncoding) ?: return@withContext
        val query = mapOf<Any?, Any?>(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to SERVICE,
            kSecAttrAccount to ACCOUNT,
            kSecAttrAccessible to kSecAttrAccessibleWhenUnlockedThisDeviceOnly,
            kSecValueData to data,
        )
        SecItemAdd(query as CFDictionaryRef, null)
    }

    override suspend fun read(): StoredToken? = withContext(Dispatchers.Default) {
        memScoped {
            val result = alloc<CFTypeRefVar>()
            val query = mapOf<Any?, Any?>(
                kSecClass to kSecClassGenericPassword,
                kSecAttrService to SERVICE,
                kSecAttrAccount to ACCOUNT,
                kSecReturnData to true,
                kSecMatchLimit to kSecMatchLimitOne,
            )
            val status = SecItemCopyMatching(query as CFDictionaryRef, result.ptr)
            if (status != errSecSuccess) return@withContext null
            val data = result.value as? NSData ?: return@withContext null
            val payload = NSString.create(data, NSUTF8StringEncoding)?.toString() ?: return@withContext null
            val split = payload.split("|", limit = 2)
            if (split.size != 2) return@withContext null
            StoredToken(split[1], split[0].toLong())
        }
    }

    override suspend fun clear() = withContext(Dispatchers.Default) {
        clearBlocking()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun clearBlocking() {
    val query = mapOf<Any?, Any?>(
        kSecClass to kSecClassGenericPassword,
        kSecAttrService to SERVICE,
        kSecAttrAccount to ACCOUNT,
    )
    SecItemDelete(query as CFDictionaryRef)
}
