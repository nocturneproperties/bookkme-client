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
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.data.remote.model.AnalyticsClientCountsRemote
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAnalyticsClientCountsDataSourceTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private val businessId = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
    private val from = LocalDate(2026, 12, 1)
    private val to = LocalDate(2026, 12, 31)
    private val fetchedAt = Instant.parse("2026-12-12T12:00:00Z")
    private val counts = AnalyticsClientCounts(3, 2, 40, 25)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        response: AnalyticsClientCountsRemote = AnalyticsClientCountsRemote(),
    ) {
        val requests = mutableListOf<HttpRequestData>()
        val client = HttpClient(
            MockEngine {
                requests += it
                respond(
                    dataSerializer.encodeToByteArray(
                        AnalyticsClientCountsRemote.serializer(),
                        response,
                    ),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        val sut = CommonAnalyticsClientCountsDataSource(client, FakeAnalyticsClientCountsDao())
    }

    @Test
    fun `reads the period from the documented endpoint`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.fetchClientCounts(businessId, from, to)

        then()
        val request = fixture.requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/api/business/$businessId/analytics/clients", request.url.encodedPath)
        assertEquals("2026-12-01", request.url.parameters["from"])
        assertEquals("2026-12-31", request.url.parameters["to"])
    }

    @Test
    fun `reads the four counts of the answer`() = runUnitTest {
        given()
        val fixture = Fixture(AnalyticsClientCountsRemote(3, 2, 40, 25))

        whenn()
        val result = fixture.sut.fetchClientCounts(businessId, from, to)

        then()
        assertEquals(counts, result)
    }

    @Test
    fun `reads an answer without the zero counts as zero`() = runUnitTest {
        given()
        val fixture = Fixture(AnalyticsClientCountsRemote(withAccount = 5))

        whenn()
        val result = fixture.sut.fetchClientCounts(businessId, from, to)

        then()
        assertEquals(AnalyticsClientCounts(0, 0, 5, 0), result)
    }

    @Test
    fun `stores the counts with the time they were fetched for the period`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.saveClientCountsInDb(businessId, from, to, counts, fetchedAt)

        then()
        assertEquals(counts, fixture.sut.observeClientCountsInDb(businessId, from, to).first())
        assertEquals(fetchedAt, fixture.sut.getClientCountsFetchedAtInDb(businessId, from, to))
        assertNull(fixture.sut.observeClientCountsInDb(businessId, from, from).first())
    }

    @Test
    fun `forgets the counts on logout`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveClientCountsInDb(businessId, from, to, counts, fetchedAt)

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertNull(fixture.sut.observeClientCountsInDb(businessId, from, to).first())
    }
}
