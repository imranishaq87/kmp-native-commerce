package dev.imranishaq.commerce

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.imranishaq.commerce.android.navigation.CommerceApp
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // A recreated activity keeps its launch intent, whose link was already opened.
        if (savedInstanceState == null) openLink(intent)
        setContent { CommerceApp() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openLink(intent)
    }

    private fun openLink(intent: Intent?) {
        intent?.dataString?.let(CommerceBootstrap::openLink)
    }
}
