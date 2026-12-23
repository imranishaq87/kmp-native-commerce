package dev.imranishaq.commerce

import android.app.Application
import dev.imranishaq.commerce.bootstrap.BootstrapConfig
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap

class CommerceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CommerceBootstrap.start(BootstrapConfig(this))
    }
}
