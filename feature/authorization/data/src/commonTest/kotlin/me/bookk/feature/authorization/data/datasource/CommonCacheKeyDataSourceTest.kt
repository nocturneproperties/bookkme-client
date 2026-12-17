package me.bookk.feature.authorization.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.DatabaseUnlocker
import me.bookk.feature.authorization.data.remote.model.CacheKeyRemote
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class CommonCacheKeyDataSourceTest {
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
        status: HttpStatusCode = HttpStatusCode.OK,
    ) {
        val key = ByteArray(32) { it.toByte() }
        val requests = mutableListOf<HttpRequestData>()
        val client = HttpClient(
            MockEngine { request ->
                requests += request
                respond(
                    dataSerializer.encodeToByteArray(
                        CacheKeyRemote.serializer(),
                        CacheKeyRemote(key),
                    ),
                    status,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        val databaseUnlocker = mock<DatabaseUnlocker>()
        val sut = CommonCacheKeyDataSource(client, databaseUnlocker)
    }

    @Test
    fun `reads the cache key of this device from the server`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.getCacheKey()

        then()
        assertEquals(HttpMethod.Get, fixture.requests.single().method)
        assertEquals("/api/auth/cache_key", fixture.requests.single().url.encodedPath)
        assertContentEquals(fixture.key, result)
    }

    @Test
    fun `reports a device signed out since its access token was issued`() = runUnitTest {
        given()
        val fixture = Fixture(HttpStatusCode.NotFound)

        whenn()
        then()
        assertFailsWith<Error> { fixture.sut.getCacheKey() }
    }

    @Test
    fun `hands the key to the database`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.databaseUnlocker.unlock(fixture.key) } returns Unit

        whenn()
        fixture.sut.unlockDatabase(fixture.key)

        then()
        verifySuspend { fixture.databaseUnlocker.unlock(fixture.key) }
    }
}
