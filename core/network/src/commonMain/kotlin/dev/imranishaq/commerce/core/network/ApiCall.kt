package dev.imranishaq.commerce.core.network

import dev.imranishaq.commerce.core.model.AppError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext

private const val READ_RETRY_LIMIT = 2
private const val FIRST_RETRY_DELAY_MS = 200L
private const val SECOND_RETRY_DELAY_MS = 400L

/**
 * Runs one repository call. [CancellationException] is rethrown.
 * Other failures become [ApiResult.Failure]. Reads may retry timeout and 503.
 */
suspend fun <T> runApiCall(
    retryReads: Boolean,
    block: suspend () -> T,
): ApiResult<T> {
    var retries = 0
    while (true) {
        coroutineContext.ensureActive()
        try {
            return ApiResult.Success(block())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: HttpStatusException) {
            val retryable = retryReads && failure.status == 503 && retries < READ_RETRY_LIMIT
            if (!retryable) return ApiResult.Failure(appErrorForStatus(failure.status, failure.body))
            delay(retryDelay(retries))
            retries += 1
        } catch (failure: Throwable) {
            val error = appErrorForThrowable(failure)
            val retryable = retryReads && error == AppError.Timeout && retries < READ_RETRY_LIMIT
            if (!retryable) return ApiResult.Failure(error)
            delay(retryDelay(retries))
            retries += 1
        }
    }
}

/** Status failure used by the mock fixture and by a future remote client. */
class HttpStatusException(
    val status: Int,
    val body: String?,
) : Exception("HTTP $status")

private fun retryDelay(retriesAlreadyUsed: Int): Long =
    if (retriesAlreadyUsed == 0) FIRST_RETRY_DELAY_MS else SECOND_RETRY_DELAY_MS
