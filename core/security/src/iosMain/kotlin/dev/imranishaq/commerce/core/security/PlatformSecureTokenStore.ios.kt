package dev.imranishaq.commerce.core.security

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.interpretObjCPointer
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFMutableDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFAllocatorDefault
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.Foundation.CFBridgingRetain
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

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class PlatformSecureTokenStore : SecureTokenStore {
    override suspend fun save(token: String, expiresAtEpochSeconds: Long) = withContext(Dispatchers.Default) {
        clearBlocking()
        val payload = "$expiresAtEpochSeconds|$token"
        val data = NSString.create(string = payload).dataUsingEncoding(NSUTF8StringEncoding) ?: return@withContext
        withKeychainQuery { query ->
            val retained = CFBridgingRetain(data)
            try {
                query.set(kSecAttrAccessible, kSecAttrAccessibleWhenUnlockedThisDeviceOnly)
                query.set(kSecValueData, retained)
                SecItemAdd(query, null)
            } finally {
                if (retained != null) CFRelease(retained)
            }
        }
        Unit
    }

    @OptIn(BetaInteropApi::class)
    override suspend fun read(): StoredToken? = withContext(Dispatchers.Default) {
        memScoped {
            val result = alloc<CFTypeRefVar>()
            val status = withKeychainQuery { query ->
                query.set(kSecReturnData, kCFBooleanTrue)
                query.set(kSecMatchLimit, kSecMatchLimitOne)
                SecItemCopyMatching(query, result.ptr)
            }
            if (status != errSecSuccess) return@withContext null
            val cfData = result.value ?: return@withContext null
            try {
                val data = interpretObjCPointer<NSData>(cfData.rawValue)
                val payload = NSString.create(data, NSUTF8StringEncoding)?.toString() ?: return@withContext null
                val split = payload.split("|", limit = 2)
                if (split.size != 2) return@withContext null
                StoredToken(split[1], split[0].toLong())
            } finally {
                CFRelease(cfData)
            }
        }
    }

    override suspend fun clear() = withContext(Dispatchers.Default) {
        clearBlocking()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun clearBlocking() {
    withKeychainQuery { query ->
        SecItemDelete(query)
    }
}

@OptIn(ExperimentalForeignApi::class)
private inline fun <T> withKeychainQuery(block: (CFMutableDictionaryRef) -> T): T {
    val query = CFDictionaryCreateMutable(
        kCFAllocatorDefault,
        0,
        kCFTypeDictionaryKeyCallBacks.ptr,
        kCFTypeDictionaryValueCallBacks.ptr,
    )!!
    val service = CFBridgingRetain(SERVICE)
    val account = CFBridgingRetain(ACCOUNT)
    try {
        query.set(kSecClass, kSecClassGenericPassword)
        query.set(kSecAttrService, service)
        query.set(kSecAttrAccount, account)
        return block(query)
    } finally {
        if (service != null) CFRelease(service)
        if (account != null) CFRelease(account)
        CFRelease(query)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun CFMutableDictionaryRef.set(key: CFStringRef?, value: CFTypeRef?) {
    CFDictionarySetValue(this, key, value)
}
