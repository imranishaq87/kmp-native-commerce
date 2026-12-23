package dev.imranishaq.commerce.core.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Shared screen store. Kotlin and Swift both read [state], send intents through
 * [dispatch], collect [effects] once, and call [close] when the owner is destroyed.
 *
 * Stopping UI collection does not close the store. See the project MVI lifecycle notes.
 */
interface Store<S, I, E> {
    val state: StateFlow<S>
    val effects: Flow<E>

    fun dispatch(intent: I)

    fun close()
}
