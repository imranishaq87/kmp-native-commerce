package dev.imranishaq.commerce.android.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.imranishaq.commerce.android.designsystem.CommerceTheme
import dev.imranishaq.commerce.android.feature.auth.LoginRoute
import dev.imranishaq.commerce.android.feature.auth.SignupRoute
import dev.imranishaq.commerce.bootstrap.CommerceBootstrap
import dev.imranishaq.commerce.core.security.SessionState

@Composable
fun CommerceApp() {
    CommerceTheme {
        val session by CommerceBootstrap.session().collectAsStateWithLifecycle()
        var showSignup by rememberSaveable { mutableStateOf(false) }
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when {
                session is SessionState.Restoring ->
                    Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                session is SessionState.Authenticated -> TabShell()
                showSignup -> SignupRoute(onLogin = { showSignup = false })
                else -> LoginRoute(onSignup = { showSignup = true })
            }
        }
    }
}
