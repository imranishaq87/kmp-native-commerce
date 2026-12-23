package dev.imranishaq.commerce.feature.auth.data

import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
internal data class SignupRequestDto(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
internal data class AuthResponseDto(
    val accessToken: String,
    val expiresInSeconds: Long,
    val userId: String,
    val displayName: String,
)
