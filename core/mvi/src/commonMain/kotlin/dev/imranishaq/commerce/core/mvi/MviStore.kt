package dev.imranishaq.commerce.core.mvi

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.concurrent.Volatile
import kotlin.coroutines.coroutineContext

/**
 * Platform-independent store.
 *
 * Intents are applied one at a time. The reducer runs under [mutex] and the next
 * state is assigned directly. Commands and effects run only after that lock is
 * released, so a retryable `StateFlow.update` lambda never starts work.
 *
 * Effects use a buffered [Channel]. Each effect is delivered to one collector.
 * If no collector is active, the effect stays buffered until collection resumes
 * or [close] drops whatever remains. [close] cancels the store scope, cancels
 * keyed commands, and ignores later [dispatch] calls.
 */
class MviStore<S : Any, I : Any, C : Any, E : Any>(
    initialState: S,
    private val reducer: Reducer<S, I, C, E>,
    private val commandHandler: CommandHandler<C, I>,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : Store<S, I, E> {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val mutex = Mutex()
    private val intents = Channel<I>(Channel.UNLIMITED)
    private val effectChannel = Channel<E>(Channel.BUFFERED)
    private val keyedJobs = mutableMapOf<String, Job>()
    private val mutableState = MutableStateFlow(initialState)

    override val state: StateFlow<S> = mutableState.asStateFlow()
    override val effects: Flow<E> = effectChannel.receiveAsFlow()

    @Volatile
    private var closed = false

    init {
        scope.launch {
            for (intent in intents) {
                process(intent)
            }
        }
    }

    override fun dispatch(intent: I) {
        if (closed) return
        intents.trySend(intent)
    }

    override fun close() {
        if (closed) return
        closed = true
        intents.close()
        effectChannel.close()
        scope.cancel()
    }

    internal fun isScopeActive(): Boolean = scope.coroutineContext[Job]?.isActive == true

    private suspend fun process(intent: I) {
        val result = mutex.withLock {
            if (closed) return
            val reduced = reducer.reduce(mutableState.value, intent)
            mutableState.value = reduced.state
            reduced
        }
        if (closed) return
        result.effects.forEach { effectChannel.send(it) }
        result.commands.forEach { launchCommand(it) }
    }

    private suspend fun launchCommand(command: C) {
        val key = (command as? KeyedCommand)?.operationKey
        if (key != null) {
            val previous = mutex.withLock { keyedJobs.remove(key) }
            previous?.cancel()
        }
        val job = scope.launch {
            try {
                commandHandler.handle(command) { result ->
                    coroutineContext.ensureActive()
                    dispatch(result)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        }
        if (key != null) {
            mutex.withLock { keyedJobs[key] = job }
            job.invokeOnCompletion {
                scope.launch {
                    mutex.withLock {
                        if (keyedJobs[key] === job) keyedJobs.remove(key)
                    }
                }
            }
        }
    }
}
