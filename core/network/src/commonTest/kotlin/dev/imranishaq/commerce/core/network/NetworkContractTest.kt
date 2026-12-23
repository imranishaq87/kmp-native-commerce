package dev.imranishaq.commerce.core.network

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.FieldError
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkContractTest {
    @Test
    fun `each mock scenario matches delay status and body`() = runTest {
        val expected = mapOf(
            MockScenario.Success to Triple(200L, 200, SUCCESS_PAGE),
            MockScenario.Empty to Triple(200L, 200, EMPTY_PAGE),
            MockScenario.Unauthorized to Triple(200L, 401, """{"code":"unauthorized"}"""),
            MockScenario.Validation to Triple(200L, 422, VALIDATION_ERROR),
            MockScenario.Server to Triple(200L, 500, """{"code":"server"}"""),
            MockScenario.Slow to Triple(1_500L, 200, SUCCESS_PAGE),
        )
        expected.forEach { (scenario, want) ->
            val fixture = fixture(scenario)
            var response: MockHttpResponse? = null
            val job = launch { response = fixture.execute() }
            advanceTimeBy(want.first - 1)
            runCurrent()
            assertTrue(job.isActive, "$scenario finished before its delay")
            advanceTimeBy(1)
            runCurrent()
            assertEquals(want.second, response?.status, scenario.name)
            assertEquals(want.third, response?.body, scenario.name)
        }
    }

    @Test
    fun `timeout scenario suspends until cancelled`() = runTest {
        val job = launch { fixture(MockScenario.Timeout).execute() }
        advanceUntilIdle()
        assertTrue(job.isActive)
        job.cancel()
        job.join()
        assertTrue(job.isCancelled)
    }

    @Test
    fun `read retries timeout twice then surfaces the error`() = runTest {
        var attempts = 0
        val result = runApiCall(retryReads = true) {
            attempts += 1
            throw HttpRequestTimeoutException("https://commerce.example/catalog", 15_000)
        }
        assertEquals(3, attempts)
        assertEquals(ApiResult.Failure(AppError.Timeout), result)
    }

    @Test
    fun `read retries 503 twice then surfaces the error`() = runTest {
        var attempts = 0
        val result = runApiCall(retryReads = true) {
            attempts += 1
            throw HttpStatusException(503, """{"code":"unavailable"}""")
        }
        assertEquals(3, attempts)
        assertEquals(ApiResult.Failure(AppError.Unexpected), result)
    }

    @Test
    fun `login and place order do not retry`() = runTest {
        var loginAttempts = 0
        val login = runApiCall(retryReads = false) {
            loginAttempts += 1
            throw HttpStatusException(503, null)
        }
        var orderAttempts = 0
        val order = runApiCall(retryReads = false) {
            orderAttempts += 1
            throw HttpRequestTimeoutException("https://commerce.example/orders", 15_000)
        }
        assertEquals(1, loginAttempts)
        assertEquals(1, orderAttempts)
        assertIs<ApiResult.Failure>(login)
        assertEquals(ApiResult.Failure(AppError.Timeout), order)
    }

    @Test
    fun `status and body map to app error`() {
        assertEquals(AppError.Unauthorized, appErrorForStatus(401, null))
        assertEquals(AppError.NotFound, appErrorForStatus(404, null))
        assertEquals(
            AppError.Validation(listOf(FieldError("email", "email.invalid"))),
            appErrorForStatus(422, VALIDATION_ERROR),
        )
        assertEquals(AppError.Unexpected, appErrorForStatus(500, null))
        assertEquals(AppError.Offline, appErrorForThrowable(IllegalStateException("device offline")))
    }

    @Test
    fun `cancellation is rethrown from mapping and api call`() = runTest {
        assertFailsWith<CancellationException> {
            appErrorForThrowable(CancellationException("stopped"))
        }
        assertFailsWith<CancellationException> {
            runApiCall(retryReads = true) {
                throw CancellationException("stopped")
            }
        }
    }

    @Test
    fun `fixture json parses and missing required field fails`() {
        val page = CommerceJson.decodeFromString(PageDto.serializer(ItemDto.serializer()), SUCCESS_PAGE)
        assertEquals(1, page.items.size)
        assertEquals("sku-1", page.items.single().id)
        assertFailsWith<SerializationException> {
            CommerceJson.decodeFromString(PageDto.serializer(ItemDto.serializer()), MISSING_PAGE_FIELD)
        }
        val unknown = """{"items":[],"page":1,"pageSize":20,"totalCount":0,"extra":true}"""
        val empty = CommerceJson.decodeFromString(PageDto.serializer(ItemDto.serializer()), unknown)
        assertEquals(0, empty.totalCount)
    }

    @Test
    fun `authorization header is redacted`() {
        val line = redactHeader("Authorization", "Bearer mock.access.success")
        assertFalse(line.contains("mock.access.success"))
        assertEquals("Authorization=<redacted>", line)
        assertEquals("event=catalog.read status=200", networkEvent("catalog.read", 200))
    }
}

@Serializable
private data class ItemDto(val id: String)

private fun fixture(scenario: MockScenario) = MockScenarioFixture(
    scenario = scenario,
    successBody = SUCCESS_PAGE,
    emptyBody = EMPTY_PAGE,
    validationBody = VALIDATION_ERROR,
)

private const val SUCCESS_PAGE = """{"items":[{"id":"sku-1"}],"page":1,"pageSize":20,"totalCount":1}"""
private const val EMPTY_PAGE = """{"items":[],"page":1,"pageSize":20,"totalCount":0}"""
private const val VALIDATION_ERROR = """{"fields":[{"field":"email","code":"email.invalid"}]}"""
private const val MISSING_PAGE_FIELD = """{"items":[],"page":1,"pageSize":20}"""
