package dev.imranishaq.commerce.feature.auth.data

import dev.imranishaq.commerce.core.network.ApiResult
import dev.imranishaq.commerce.core.network.CommerceJson
import dev.imranishaq.commerce.core.network.HttpStatusException
import dev.imranishaq.commerce.core.network.MockScenario
import dev.imranishaq.commerce.core.network.MockScenarioFixture
import dev.imranishaq.commerce.core.network.runApiCall
import kotlinx.coroutines.delay

/** In-process auth fixture. It does not authenticate a person. */
internal class MockAuthApi(
    private val scenario: MockScenario = MockScenario.Success,
) {
    suspend fun login(request: LoginRequestDto): ApiResult<AuthResponseDto> =
        submit(displayName = nameFrom(request.email))

    suspend fun signup(request: SignupRequestDto): ApiResult<AuthResponseDto> =
        submit(displayName = request.name.trim())

    private suspend fun submit(displayName: String): ApiResult<AuthResponseDto> {
        val body = CommerceJson.encodeToString(
            AuthResponseDto.serializer(),
            AuthResponseDto("mock.access.${scenario.name.lowercase()}", 3600, "user-1", displayName),
        )
        val fixture = MockScenarioFixture(
            scenario = scenario,
            successBody = body,
            emptyBody = body,
            validationBody = """{"fields":[{"field":"email","code":"email.invalid"}]}""",
        )
        return runApiCall(retryReads = false) {
            val response = fixture.execute()
            if (response.status !in 200..299) throw HttpStatusException(response.status, response.body)
            delay(0)
            CommerceAuthJson.decode(response.body)
        }.let { result ->
            when (result) {
                is ApiResult.Success -> ApiResult.Success(result.value)
                is ApiResult.Failure -> result
            }
        }
    }
}

internal object CommerceAuthJson {
    fun decode(body: String): AuthResponseDto =
        CommerceJson.decodeFromString(AuthResponseDto.serializer(), body)
}

/** The fixture has no stored name at login, so "demo.shopper@…" becomes "Demo Shopper". */
private fun nameFrom(email: String): String =
    email.substringBefore('@').split('.', '_', '-').filter { it.isNotEmpty() }
        .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
