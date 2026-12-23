package dev.imranishaq.commerce.feature.profile.domain

import dev.imranishaq.commerce.feature.profile.api.ProfileRepository

class LoadProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke() = repository.profile()
}

class UpdateProfileNameUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(name: String) = repository.updateName(name)
}

class LogoutProfileUseCase(
    private val logout: suspend () -> Unit,
) {
    suspend operator fun invoke() = logout()
}
