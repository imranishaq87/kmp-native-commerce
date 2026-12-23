package dev.imranishaq.commerce.bootstrap

import dev.imranishaq.commerce.core.database.DriverFactory
import dev.imranishaq.commerce.core.security.PlatformSecureTokenStore
import dev.imranishaq.commerce.core.security.SecureTokenStore

actual class BootstrapConfig

internal actual fun platformDriverFactory(config: BootstrapConfig): DriverFactory =
    DriverFactory()

internal actual fun platformTokenStore(config: BootstrapConfig): SecureTokenStore =
    PlatformSecureTokenStore()
