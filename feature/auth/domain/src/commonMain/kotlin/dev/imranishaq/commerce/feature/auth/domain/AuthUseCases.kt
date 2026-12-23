package dev.imranishaq.commerce.feature.auth.domain

import dev.imranishaq.commerce.feature.auth.api.AuthRepository
import dev.imranishaq.commerce.feature.auth.api.AuthResult
import dev.imranishaq.commerce.feature.auth.model.AuthSession

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AuthResult =
        repository.login(email.trim(), password)
}

class SignupUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String): AuthResult =
        repository.signup(name.trim(), email.trim(), password)
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}

class RestoreSessionUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): AuthSession? = repository.restore()
}
