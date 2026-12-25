package dev.imranishaq.commerce.core.network

import dev.imranishaq.commerce.core.model.AppError
import dev.imranishaq.commerce.core.model.FieldError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

fun appErrorForStatus(status: Int, body: String?): AppError = when (status) {
    401 -> AppError.Unauthorized
    404 -> AppError.NotFound
    422 -> AppError.Validation(parseFieldErrors(body))
    else -> AppError.Unexpected
}

fun appErrorForThrowable(throwable: Throwable): AppError {
    if (throwable is CancellationException) throw throwable
    return when (throwable) {
        is HttpRequestTimeoutException,
        is ConnectTimeoutException,
        is SocketTimeoutException,
        -> AppError.Timeout
        is SerializationException -> AppError.Unexpected
        else -> if (isOffline(throwable)) AppError.Offline else AppError.Unexpected
    }
}

internal fun parseFieldErrors(body: String?): List<FieldError> {
    if (body.isNullOrBlank()) return emptyList()
    return try {
        CommerceJson.decodeFromString(ApiErrorDto.serializer(), body).fields.map {
            FieldError(field = it.field, code = it.code)
        }
    } catch (_: SerializationException) {
        emptyList()
    } catch (_: IllegalArgumentException) {
        emptyList()
    }
}

private fun isOffline(throwable: Throwable): Boolean {
    val name = throwable::class.simpleName.orEmpty()
    return name.contains("UnresolvedAddress") ||
        name.contains("UnknownHost") ||
        name.contains("ConnectException") ||
        name.contains("DarwinHttpRequest") ||
        throwable.message.orEmpty().contains("offline", ignoreCase = true)
}
