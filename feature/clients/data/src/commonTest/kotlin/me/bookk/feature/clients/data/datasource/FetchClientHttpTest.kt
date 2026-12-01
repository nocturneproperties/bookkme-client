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
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class FetchClientHttpTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val provider = mock<PreferenceProvider>()
        val preferences = mock<Preferences>()
        val dao = mock<ClientsDao>()
        val businessId = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val id = Uuid.parse("00000000-0000-0000-0000-000000000002")
        var path: String? = null
        var method: HttpMethod? = null
        val httpClient = HttpClient(
            MockEngine {
                path = it.url.encodedPath
                method = it.method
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
                            description = "Regular",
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

        val sut = CommonClientsDataSource(httpClient, dao, provider)
    }

    @Test
    fun `gets the client from its route`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        try {
            fixture.sut.fetchClient(fixture.businessId, fixture.id)
        } finally {
            fixture.httpClient.close()
        }

        then()
        assertEquals("/api/business/${fixture.businessId}/clients/${fixture.id}", fixture.path)
        assertEquals(HttpMethod.Get, fixture.method)
    }

    @Test
    fun `returns the client of the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = try {
            fixture.sut.fetchClient(fixture.businessId, fixture.id)
        } finally {
            fixture.httpClient.close()
        }

        then()
        assertEquals(
            Client.Detached(
                id = fixture.id,
                name = "Olena",
                lastName = "Kovalenko",
                phone = "+380501",
                email = null,
                businessId = fixture.businessId,
                description = "Regular",
            ),
            result,
        )
    }
}
