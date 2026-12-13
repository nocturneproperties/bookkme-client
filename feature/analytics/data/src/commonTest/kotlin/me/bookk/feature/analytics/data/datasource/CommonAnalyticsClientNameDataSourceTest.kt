package me.bookk.feature.analytics.data.datasource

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
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.data.remote.model.AnalyticsClientsByIdsRequest
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAnalyticsClientNameDataSourceTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private val businessId = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
    private val anna = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val boris = Uuid.parse("00000000-0000-0000-0000-000000000002")

    @Serializable
    private class ServerClient(
        @ProtoNumber(1) val id: Uuid,
        @ProtoNumber(2) val name: String,
        @ProtoNumber(3) val lastName: String,
        @ProtoNumber(4) val phone: String?,
        @ProtoNumber(5) val email: String?,
        @ProtoNumber(6) val userId: Uuid?,
    )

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
        clients: List<ServerClient> = emptyList(),
    ) {
        val requests = mutableListOf<HttpRequestData>()
        val dao = FakeAnalyticsClientNameDao()
        val client = HttpClient(
            MockEngine {
                requests += it
                if (status == HttpStatusCode.OK) {
                    respond(
                        dataSerializer.encodeToByteArray(
                            ListSerializer(ServerClient.serializer()),
                            clients,
                        ),
                        status,
                        headersOf(
                            HttpHeaders.ContentType,
                            ContentType.Application.ProtoBuf.toString(),
                        ),
                    )
                } else {
                    respond("Not found", status)
                }
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
            expectSuccess = true
        }
        val sut = CommonAnalyticsClientNameDataSource(client, dao)

        suspend fun fetch(
            businessId: Uuid,
            vararg clientIds: Uuid,
        ): Map<Uuid, AnalyticsClientName.Named> {
            return try {
                sut.fetchClientNames(businessId, clientIds.toList())
            } finally {
                client.close()
            }
        }

        fun requestedIds(): List<Uuid> {
            val body = requests.single().body as OutgoingContent.ByteArrayContent
            return dataSerializer.decodeFromByteArray(
                AnalyticsClientsByIdsRequest.serializer(),
                body.bytes(),
            ).ids
        }
    }

    @Test
    fun `posts the client ids to the documented endpoint`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.fetch(businessId, anna, boris)

        then()
        val request = fixture.requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("/api/business/$businessId/clients/bulk", request.url.encodedPath)
        assertEquals(listOf(anna, boris), fixture.requestedIds())
    }

    @Test
    fun `names each client the server answers with`() = runUnitTest {
        given()
        val fixture = Fixture(
            clients = listOf(ServerClient(anna, "Anna", "Koval", "+380", null, Uuid.random())),
        )

        whenn()
        val result = fixture.fetch(businessId, anna, boris)

        then()
        assertEquals(mapOf(anna to AnalyticsClientName.Named("Anna", "Koval")), result)
    }

    @Test
    fun `reports a denied read as not found`() = runUnitTest {
        given()
        val fixture = Fixture(status = HttpStatusCode.NotFound)

        whenn()
        val result = runCatching { fixture.fetch(businessId, anna) }

        then()
        assertFailsWith<Error.NotFound> { result.getOrThrow() }
    }

    @Test
    fun `reads back the stored names and removed clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        val names = mapOf(
            anna to AnalyticsClientName.Named("Anna", "Koval"),
            boris to AnalyticsClientName.Removed,
        )

        whenn()
        fixture.sut.saveClientNamesInDb(businessId, names)

        then()
        assertEquals(names, fixture.sut.observeClientNamesInDb(businessId).first())
    }

    @Test
    fun `forgets the names on logout`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveClientNamesInDb(businessId, mapOf(anna to AnalyticsClientName.Removed))

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertEquals(emptyMap(), fixture.sut.observeClientNamesInDb(businessId).first())
    }
}
