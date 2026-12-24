package dev.imranishaq.commerce.feature.profile.presenter

import dev.imranishaq.commerce.core.mvi.MviStore
import dev.imranishaq.commerce.core.mvi.ReduceResult
import dev.imranishaq.commerce.core.mvi.Reducer
import dev.imranishaq.commerce.core.mvi.ScreenPhase
import dev.imranishaq.commerce.core.mvi.Store
import dev.imranishaq.commerce.feature.profile.domain.LoadProfileUseCase
import dev.imranishaq.commerce.feature.profile.domain.LogoutProfileUseCase
import dev.imranishaq.commerce.feature.profile.domain.UpdateProfileNameUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class ProfileState(
    val name: String = "",
    val email: String = "",
    val draftName: String = "",
    val phase: ScreenPhase = ScreenPhase.Idle,
) {
    val canSave: Boolean get() = draftName.trim().length >= 2 && draftName.trim() != name
}

sealed interface ProfileIntent {
    data object Appear : ProfileIntent
    data class Loaded(val name: String, val email: String) : ProfileIntent
    data class NameChanged(val value: String) : ProfileIntent
    data object Save : ProfileIntent
    data object OpenOrders : ProfileIntent
    data object OpenSettings : ProfileIntent
    data object Logout : ProfileIntent
    data object LoggedOut : ProfileIntent
}

sealed interface ProfileEffect {
    data object OpenOrders : ProfileEffect
    data object OpenSettings : ProfileEffect
    data object LoggedOut : ProfileEffect
}

internal sealed interface ProfileCommand {
    data object Load : ProfileCommand
    data class Save(val name: String) : ProfileCommand
    data object Logout : ProfileCommand
}

class ProfileStore(
    load: LoadProfileUseCase,
    update: UpdateProfileNameUseCase,
    logout: LogoutProfileUseCase,
) : Store<ProfileState, ProfileIntent, ProfileEffect> {
    private val store = MviStore(
        initialState = ProfileState(),
        reducer = Reducer<ProfileState, ProfileIntent, ProfileCommand, ProfileEffect> { state, intent ->
            when (intent) {
                ProfileIntent.Appear ->
                    ReduceResult(state.copy(phase = ScreenPhase.Loading), commands = listOf(ProfileCommand.Load))
                is ProfileIntent.Loaded -> ReduceResult(
                    state.copy(
                        name = intent.name,
                        email = intent.email,
                        draftName = intent.name,
                        phase = ScreenPhase.Content,
                    ),
                )
                is ProfileIntent.NameChanged -> ReduceResult(state.copy(draftName = intent.value))
                ProfileIntent.Save ->
                    ReduceResult(state, commands = listOf(ProfileCommand.Save(state.draftName)).filter { state.canSave })
                ProfileIntent.OpenOrders -> ReduceResult(state, effects = listOf(ProfileEffect.OpenOrders))
                ProfileIntent.OpenSettings -> ReduceResult(state, effects = listOf(ProfileEffect.OpenSettings))
                ProfileIntent.Logout -> ReduceResult(state, commands = listOf(ProfileCommand.Logout))
                ProfileIntent.LoggedOut -> ReduceResult(state, effects = listOf(ProfileEffect.LoggedOut))
            }
        },
        commandHandler = { command, dispatch ->
            when (command) {
                ProfileCommand.Load -> {
                    val profile = load()
                    dispatch(ProfileIntent.Loaded(profile?.name.orEmpty(), profile?.email.orEmpty()))
                }
                is ProfileCommand.Save -> {
                    val profile = update(command.name)
                    dispatch(ProfileIntent.Loaded(profile?.name.orEmpty(), profile?.email.orEmpty()))
                }
                ProfileCommand.Logout -> {
                    logout()
                    dispatch(ProfileIntent.LoggedOut)
                }
            }
        },
    )

    override val state: StateFlow<ProfileState> = store.state
    override val effects: Flow<ProfileEffect> = store.effects
    override fun dispatch(intent: ProfileIntent) = store.dispatch(intent)
    override fun close() = store.close()
}
