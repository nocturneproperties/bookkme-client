package me.bookk.feature.authorization.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.io.IOException
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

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
        failure: MockRequestHandler,
    ) {
        val provider = mock<PreferenceProvider>()
        val preferences = mock<Preferences>()
        var requestCount = 0
        val client = HttpClient(
            MockEngine { request ->
                requestCount++
                failure(request)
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
            every { provider.get(any()) } returns preferences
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
}
