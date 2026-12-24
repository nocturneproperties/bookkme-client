package me.bookk.feature.authorization.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.io.IOException
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.BusinessServerError
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RefreshTokenHttpTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        handler: MockRequestHandler,
    ) {
        val provider = mock<PreferenceProvider>()
        val preferences = mock<Preferences>()
        var requestCount = 0
        val requests = mutableListOf<HttpRequestData>()
        val client = HttpClient(
            MockEngine { request ->
                requestCount++
                requests += request
                handler(request)
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            install(HttpRequestRetry) {
                retryOnServerErrors(maxRetries = 3)
                retryOnExceptionIf { _, cause -> cause is IOException }
                delayMillis { 0 }
            }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }

        init {
            every { provider.getEncrypted("authorization_prefs") } returns preferences
        }

        val sut = CommonAuthorizationDataSource(client, client, provider, mock())
    }

    @Test
    fun `sends a failed refresh once because the server may have rotated the token`() =
        runUnitTest {
            given()
            val fixture = Fixture { respond(ByteArray(0), HttpStatusCode.InternalServerError) }

            whenn()
            assertFailsWith<Error.InternalServerError> { fixture.sut.refreshToken("refresh") }

            then()
            assertEquals(1, fixture.requestCount)
        }

    @Test
    fun `sends a refresh that lost its connection once`() = runUnitTest {
        given()
        val fixture = Fixture { throw IOException("connection lost") }

        whenn()
        assertFailsWith<Error.NoConnectionError> { fixture.sut.refreshToken("refresh") }

        then()
        assertEquals(1, fixture.requestCount)
    }

    @Test
    fun `sends the stored refresh token in the Authorization header`() = runUnitTest {
        given()
        val fixture = Fixture { respondTokens(TokenInfoResponse("access", "refresh-2")) }

        whenn()
        val result = fixture.sut.refreshToken("refresh")

        then()
        assertEquals("Bearer refresh", fixture.requests.single().headers[HttpHeaders.Authorization])
        assertEquals(TokenInfo("access", "refresh-2"), result)
    }

    @Test
    fun `refreshes from the cookie without an Authorization header`() = runUnitTest {
        given()
        val fixture = Fixture { respondTokens(TokenInfoResponse("access", null)) }

        whenn()
        val result = fixture.sut.refreshToken(null)

        then()
        assertNull(fixture.requests.single().headers[HttpHeaders.Authorization])
        assertEquals(TokenInfo("access", null), result)
    }

    @Test
    fun `reports an ended demo by its error code instead of a rejected session`() = runUnitTest {
        given()
        val fixture = Fixture { respondUnauthorized(AuthErrorCodes.DEMO_EXPIRED) }

        whenn()
        val failure = assertFailsWith<Error.BusinessError> { fixture.sut.refreshToken("refresh") }

        then()
        assertEquals(AuthErrorCodes.DEMO_EXPIRED, failure.errorCode)
    }

    @Test
    fun `reports any other refused refresh as unauthorized`() = runUnitTest {
        given()
        val withCode = Fixture { respondUnauthorized(errorCode = 8) }
        val withoutBody = Fixture { respond(ByteArray(0), HttpStatusCode.Unauthorized) }

        whenn()
        val failures = listOf(withCode, withoutBody).map { fixture ->
            runCatching { fixture.sut.refreshToken("refresh") }.exceptionOrNull()
        }

        then()
        assertTrue(failures.all { it is Error.Unauthorized })
    }

    private fun MockRequestHandleScope.respondUnauthorized(errorCode: Int): HttpResponseData {
        return respond(
            dataSerializer.encodeToByteArray(
                BusinessServerError.serializer(),
                BusinessServerError(errorCode, "refused"),
            ),
            HttpStatusCode.Unauthorized,
            headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
        )
    }

    private fun MockRequestHandleScope.respondTokens(tokens: TokenInfoResponse): HttpResponseData {
        return respond(
            dataSerializer.encodeToByteArray(TokenInfoResponse.serializer(), tokens),
            HttpStatusCode.OK,
            headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
        )
    }
}
