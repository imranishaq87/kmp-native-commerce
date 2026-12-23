package dev.imranishaq.commerce.core.mvi

import dev.imranishaq.commerce.core.model.AppError

sealed interface ScreenPhase {
    data object Idle : ScreenPhase
    data object Loading : ScreenPhase
    data object Refreshing : ScreenPhase
    data object Empty : ScreenPhase
    data object Content : ScreenPhase
    data class Failed(val error: AppError) : ScreenPhase
}

sealed interface FieldStatus {
    data object Untouched : FieldStatus
    data object Valid : FieldStatus
    data class Invalid(val code: String) : FieldStatus
}
