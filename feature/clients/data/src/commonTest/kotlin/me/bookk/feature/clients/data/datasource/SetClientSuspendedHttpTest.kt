package me.bookk.feature.clients.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.dao.ClientsDao
import me.bookk.feature.clients.data.remote.model.ClientRemote
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class SetClientSuspendedHttpTest {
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
        suspendedAt: Instant? = null,
    ) {
        val provider = mock<PreferenceProvider>()
        val preferences = mock<Preferences>()
        val businessId = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val id = Uuid.parse("00000000-0000-0000-0000-000000000002")
        var path: String? = null
        var method: HttpMethod? = null
        var body: ByteArray = byteArrayOf()
        val httpClient = HttpClient(
            MockEngine {
                path = it.url.encodedPath
                method = it.method
                body = (it.body as OutgoingContent.ByteArrayContent).bytes()
                respond(
                    content = dataSerializer.encodeToByteArray(
                        ClientRemote.serializer(),
                        ClientRemote(
                            id = id,
                            name = "Olena",
                            lastName = "Kovalenko",
                            phone = "+380501",
                            email = null,
                            userId = null,
                            description = null,
                            suspendedAt = suspendedAt,
                        ),
                    ),
                    status = HttpStatusCode.OK,
                    headers = headersOf(
                        HttpHeaders.ContentType,
                        ContentType.Application.ProtoBuf.toString(),
                    ),
                )
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }

        init {
            every { provider.get(any()) } returns preferences
        }

        val sut = CommonClientsDataSource(httpClient, mock<ClientsDao>(), provider)

        suspend fun setSuspended(suspended: Boolean): Client {
            return try {
                sut.setClientSuspended(businessId, id, suspended)
            } finally {
                httpClient.close()
            }
        }

        fun bodyWithoutId(): ByteArray {
            return body.copyOfRange(ID_FIELD_SIZE, body.size)
        }
    }

    @Test
    fun `patches the client at its route`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.setSuspended(true)

        then()
        assertEquals("/api/business/${fixture.businessId}/clients/${fixture.id}", fixture.path)
        assertEquals(HttpMethod.Patch, fixture.method)
    }

    @Test
    fun `sends only the id and the flag when suspending`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.setSuspended(true)

        then()
        assertContentEquals(byteArrayOf(SUSPENDED_TAG, 1), fixture.bodyWithoutId())
    }

    @Test
    fun `sends the flag as false when clearing the suspension`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.setSuspended(false)

        then()
        assertContentEquals(byteArrayOf(SUSPENDED_TAG, 0), fixture.bodyWithoutId())
    }

    @Test
    fun `returns the time the client was suspended`() = runUnitTest {
        given()
        val suspendedAt = Instant.fromEpochMilliseconds(1_800_000_000_000)
        val fixture = Fixture(suspendedAt)

        whenn()
        val result = fixture.setSuspended(true)

        then()
        assertEquals(suspendedAt, result.suspendedAt)
    }

    @Test
    fun `returns no suspension time once it is cleared`() = runUnitTest {
        given()
        val fixture = Fixture(suspendedAt = null)

        whenn()
        val result = fixture.setSuspended(false)

        then()
        assertNull(result.suspendedAt)
    }

    private companion object {
        const val UUID_TEXT_LENGTH = 36
        const val ID_FIELD_SIZE = UUID_TEXT_LENGTH + 2
        const val SUSPENDED_TAG: Byte = 0x40
    }
}
