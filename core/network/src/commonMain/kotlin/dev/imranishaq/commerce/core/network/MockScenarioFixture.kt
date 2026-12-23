package dev.imranishaq.commerce.core.network

import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * In-process mock scenarios from the mock-API spec. This fixture does not
 * authenticate a person or authorize an action.
 */
enum class MockScenario {
    Success,
    Empty,
    Unauthorized,
    Validation,
    Server,
    Timeout,
    Slow,
}

data class MockHttpResponse(
    val status: Int,
    val body: String,
)

class MockScenarioFixture(
    private val scenario: MockScenario,
    private val successBody: String,
    private val emptyBody: String,
    private val validationBody: String,
    private val unauthorizedBody: String = """{"code":"unauthorized"}""",
    private val serverBody: String = """{"code":"server"}""",
) {
    suspend fun execute(): MockHttpResponse {
        if (scenario == MockScenario.Timeout) {
            suspendCancellableCoroutine<Nothing> { }
        }
        delay(delayMillis(scenario))
        return MockHttpResponse(status = statusOf(scenario), body = bodyOf(scenario))
    }

    private fun delayMillis(scenario: MockScenario): Long = when (scenario) {
        MockScenario.Slow -> 1_500
        MockScenario.Timeout -> 0
        else -> 200
    }

    private fun statusOf(scenario: MockScenario): Int = when (scenario) {
        MockScenario.Success, MockScenario.Empty, MockScenario.Slow -> 200
        MockScenario.Unauthorized -> 401
        MockScenario.Validation -> 422
        MockScenario.Server -> 500
        MockScenario.Timeout -> error("Timeout has no HTTP status")
    }

    private fun bodyOf(scenario: MockScenario): String = when (scenario) {
        MockScenario.Success, MockScenario.Slow -> successBody
        MockScenario.Empty -> emptyBody
        MockScenario.Unauthorized -> unauthorizedBody
        MockScenario.Validation -> validationBody
        MockScenario.Server -> serverBody
        MockScenario.Timeout -> error("Timeout has no body")
    }
}
