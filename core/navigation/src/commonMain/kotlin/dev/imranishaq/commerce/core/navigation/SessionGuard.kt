package dev.imranishaq.commerce.core.navigation

import dev.imranishaq.commerce.core.security.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.getAndUpdate

sealed interface GuardDecision {
    data class Open(val route: AppRoute) : GuardDecision

    data class RedirectToLogin(val pending: AppRoute) : GuardDecision
}

fun guard(route: AppRoute, session: SessionState): GuardDecision {
    if (route.isPublic() || route == AppRoute.Unrecognized) return GuardDecision.Open(route)
    return when (session) {
        is SessionState.Authenticated -> GuardDecision.Open(route)
        SessionState.Restoring, SessionState.Anonymous, SessionState.Expired ->
            GuardDecision.RedirectToLogin(route)
    }
}

/** Holds one route until the signed-in shell opens it. A newer link replaces an unopened one. */
class PendingRoute {
    private val mutable = MutableStateFlow<AppRoute?>(null)

    val routes: Flow<AppRoute> = mutable.filterNotNull()

    fun remember(route: AppRoute) {
        mutable.value = route
    }

    fun consume(): AppRoute? = mutable.getAndUpdate { null }
}
