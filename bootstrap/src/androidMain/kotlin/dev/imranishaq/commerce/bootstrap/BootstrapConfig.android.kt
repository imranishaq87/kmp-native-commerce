package dev.imranishaq.commerce.bootstrap

import android.content.Context
import dev.imranishaq.commerce.core.database.DriverFactory
import dev.imranishaq.commerce.core.security.PlatformSecureTokenStore
import dev.imranishaq.commerce.core.security.SecureTokenStore

actual class BootstrapConfig(
    val context: Context,
)

internal actual fun platformDriverFactory(config: BootstrapConfig): DriverFactory =
    DriverFactory(config.context.applicationContext)

internal actual fun platformTokenStore(config: BootstrapConfig): SecureTokenStore =
    PlatformSecureTokenStore(config.context.applicationContext)
