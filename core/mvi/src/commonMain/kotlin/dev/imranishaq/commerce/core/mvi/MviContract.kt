package dev.imranishaq.commerce.core.mvi

/**
 * Result of one pure state transition.
 *
 * [state] is the next immutable screen state. [commands] are async work the store
 * starts after the state write. [effects] are one-shot UI events.
 */
data class ReduceResult<S, C, E>(
    val state: S,
    val commands: List<C> = emptyList(),
    val effects: List<E> = emptyList(),
)

/** Synchronous, side-effect-free transition from the current state and one intent. */
fun interface Reducer<S, I, C, E> {
    fun reduce(state: S, intent: I): ReduceResult<S, C, E>
}

/**
 * A command that replaces any in-flight command with the same [operationKey].
 * Search uses this so a newer query cancels the previous one.
 */
interface KeyedCommand {
    val operationKey: String
}

/**
 * Runs one command and reports completion by dispatching result intents.
 * Implementations must rethrow [kotlin.coroutines.cancellation.CancellationException].
 */
fun interface CommandHandler<C, I> {
    suspend fun handle(command: C, dispatch: suspend (I) -> Unit)
}
