package dev.imranishaq.commerce.bootstrap

import dev.imranishaq.commerce.core.mvi.Store
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

fun <S : Any, I : Any, E : Any> Store<S, I, E>.stateFlow(): StateFlow<S> = state

fun <S : Any, I : Any, E : Any> Store<S, I, E>.effectFlow(): Flow<E> = effects
