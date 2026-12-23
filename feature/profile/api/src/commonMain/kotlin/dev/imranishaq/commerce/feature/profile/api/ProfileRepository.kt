package dev.imranishaq.commerce.feature.profile.api

import dev.imranishaq.commerce.feature.profile.model.Profile

interface ProfileRepository {
    suspend fun profile(): Profile?

    suspend fun updateName(name: String): Profile?
}
