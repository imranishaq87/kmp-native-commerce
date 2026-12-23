package dev.imranishaq.commerce.feature.auth.api

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.feature.auth.model.AuthSession

sealed interface AuthResult {
    data class Ok(val session: AuthSession) : AuthResult
    data class Err(val error: AppError) : AuthResult
}

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult

    suspend fun signup(name: String, email: String, password: String): AuthResult

    suspend fun logout()

    suspend fun restore(): AuthSession?
}
