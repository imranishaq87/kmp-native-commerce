package dev.imranishaq.commerce.core.mvi

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MviStoreTest {
    @Test
    fun `reducer returns state commands and effects without a coroutine`() {
        val result = formReducer.reduce(FormState(), FormIntent.Submit)
        assertEquals(LoadPhase.Loading, result.state.phase)
        assertEquals(listOf(FormCommand.Submit), result.commands)
        assertEquals(listOf(FormEffect.Navigated), result.effects)
    }

    @Test
    fun `second submit while loading emits no command`() {
        val loading = FormState(phase = LoadPhase.Loading)
        val result = formReducer.reduce(loading, FormIntent.Submit)
        assertEquals(loading, result.state)
        assertTrue(result.commands.isEmpty())
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun `concurrent increments both apply`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val store = MviStore(
            initialState = CounterState(),
            reducer = counterReducer,
            commandHandler = { _, _ -> },
            dispatcher = dispatcher,
        )
        launch(dispatcher) { store.dispatch(CounterIntent.Increment) }
        launch(dispatcher) { store.dispatch(CounterIntent.Increment) }
        advanceUntilIdle()
        assertEquals(2, store.state.value.count)
        store.close()
    }

    @Test
    fun `duplicate submit runs one command`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        var starts = 0
        val store = MviStore(
            initialState = FormState(),
            reducer = formReducer,
            commandHandler = { _, dispatch ->
                starts += 1
                delay(1_000)
                dispatch(FormIntent.Succeeded)
            },
            dispatcher = dispatcher,
        )
        store.dispatch(FormIntent.Submit)
        store.dispatch(FormIntent.Submit)
        advanceUntilIdle()
        assertEquals(1, starts)
        assertEquals(LoadPhase.Content, store.state.value.phase)
        store.close()
    }

    @Test
    fun `newer search cancels the previous result`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val store = MviStore(
            initialState = SearchState(),
            reducer = searchReducer,
            commandHandler = { command, dispatch ->
                delay(500)
                dispatch(SearchIntent.Results(command.query))
            },
            dispatcher = dispatcher,
        )
        store.dispatch(SearchIntent.QueryChanged("a"))
        testScheduler.advanceTimeBy(100)
        store.dispatch(SearchIntent.QueryChanged("ab"))
        advanceUntilIdle()
        assertEquals(listOf("ab"), store.state.value.results)
        store.close()
    }

    @Test
    fun `cancellation is not stored as a failure`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        var sawCancellation = false
        val store = MviStore(
            initialState = SearchState(),
            reducer = searchReducer,
            commandHandler = { _, _ ->
                try {
                    delay(Long.MAX_VALUE)
                } catch (cancelled: CancellationException) {
                    sawCancellation = true
                    throw cancelled
                }
            },
            dispatcher = dispatcher,
        )
        store.dispatch(SearchIntent.QueryChanged("a"))
        testScheduler.advanceTimeBy(1)
        store.dispatch(SearchIntent.QueryChanged("b"))
        advanceUntilIdle()
        assertTrue(sawCancellation)
        assertEquals(emptyList(), store.state.value.results)
        store.close()
    }

    @Test
    fun `effect is delivered once to a late collector`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val store = MviStore(
            initialState = FormState(),
            reducer = formReducer,
            commandHandler = { _, _ -> },
            dispatcher = dispatcher,
        )
        store.dispatch(FormIntent.Submit)
        advanceUntilIdle()
        val first = mutableListOf<FormEffect>()
        val collect = launch(dispatcher) {
            store.effects.collect { first += it }
        }
        advanceUntilIdle()
        assertEquals(listOf<FormEffect>(FormEffect.Navigated), first)
        collect.cancel()
        val second = mutableListOf<FormEffect>()
        val again = launch(dispatcher) {
            store.effects.collect { second += it }
        }
        advanceUntilIdle()
        assertTrue(second.isEmpty())
        again.cancel()
        store.close()
    }

    @Test
    fun `close ignores a late result and cancels the scope`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val store = MviStore(
            initialState = FormState(),
            reducer = formReducer,
            commandHandler = { _, dispatch ->
                delay(5_000)
                dispatch(FormIntent.Succeeded)
            },
            dispatcher = dispatcher,
        )
        store.dispatch(FormIntent.Submit)
        testScheduler.advanceTimeBy(1)
        store.close()
        advanceUntilIdle()
        assertEquals(LoadPhase.Loading, store.state.value.phase)
        assertFalse(store.isScopeActive())
        store.dispatch(FormIntent.Succeeded)
        advanceUntilIdle()
        assertEquals(LoadPhase.Loading, store.state.value.phase)
    }
}

private enum class LoadPhase { Idle, Loading, Content }

private data class FormState(
    val phase: LoadPhase = LoadPhase.Idle,
)

private sealed interface FormIntent {
    data object Submit : FormIntent
    data object Succeeded : FormIntent
}

private sealed interface FormCommand {
    data object Submit : FormCommand
}

private sealed interface FormEffect {
    data object Navigated : FormEffect
}

private val formReducer = Reducer<FormState, FormIntent, FormCommand, FormEffect> { state, intent ->
    when (intent) {
        FormIntent.Submit -> {
            if (state.phase == LoadPhase.Loading) {
                ReduceResult(state)
            } else {
                ReduceResult(
                    state = state.copy(phase = LoadPhase.Loading),
                    commands = listOf(FormCommand.Submit),
                    effects = listOf(FormEffect.Navigated),
                )
            }
        }
        FormIntent.Succeeded -> ReduceResult(state.copy(phase = LoadPhase.Content))
    }
}

private data class CounterState(val count: Int = 0)

private sealed interface CounterIntent {
    data object Increment : CounterIntent
}

private val counterReducer = Reducer<CounterState, CounterIntent, Unit, Unit> { state, intent ->
    when (intent) {
        CounterIntent.Increment -> ReduceResult(state.copy(count = state.count + 1))
    }
}

private data class SearchState(
    val query: String = "",
    val results: List<String> = emptyList(),
)

private sealed interface SearchIntent {
    data class QueryChanged(val query: String) : SearchIntent
    data class Results(val query: String) : SearchIntent
}

private data class SearchCommand(
    val query: String,
) : KeyedCommand {
    override val operationKey: String = "search"
}

private val searchReducer = Reducer<SearchState, SearchIntent, SearchCommand, Unit> { state, intent ->
    when (intent) {
        is SearchIntent.QueryChanged -> ReduceResult(
            state = state.copy(query = intent.query, results = emptyList()),
            commands = listOf(SearchCommand(intent.query)),
        )
        is SearchIntent.Results -> {
            if (intent.query != state.query) {
                ReduceResult(state)
            } else {
                ReduceResult(state.copy(results = listOf(intent.query)))
            }
        }
    }
}
