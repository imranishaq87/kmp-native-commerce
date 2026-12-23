package dev.imranishaq.commerce.core.navigation

import dev.imranishaq.commerce.core.security.SessionState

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

class PendingRoute {
    var route: AppRoute? = null
        private set

    fun remember(route: AppRoute) {
        this.route = route
    }

    fun consume(): AppRoute? {
        val current = route
        route = null
        return current
    }
}
