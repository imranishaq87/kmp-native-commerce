package dev.imranishaq.commerce.feature.auth.model

import dev.imranishaq.commerce.core.model.UserId

data class AuthUser(
    val id: UserId,
    val displayName: String,
    val email: String,
)

data class AuthSession(
    val user: AuthUser,
    val expiresAtEpochSeconds: Long,
)
