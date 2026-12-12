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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import library.money.api.Money
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.data.remote.model.AnalyticsClientVisitsRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsVisitRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsVisitStatusRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsVisitsRemote
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAnalyticsVisitDataSourceTest {
    private val testDispatcher = UnconfinedTestDispatcher()
    private val anna = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val boris = Uuid.parse("00000000-0000-0000-0000-000000000002")
    private val firstEmployeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e1")
    private val secondEmployeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e2")

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        response: AnalyticsVisitsRemote,
    ) {
        val businessId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
        val requests = mutableListOf<HttpRequestData>()
        val client = HttpClient(
            MockEngine {
                requests += it
                respond(
                    dataSerializer.encodeToByteArray(AnalyticsVisitsRemote.serializer(), response),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        val sut = CommonAnalyticsVisitDataSource(client, FakeAnalyticsVisitDao())

        suspend fun fetch(since: String? = null): AnalyticsVisitChanges {
            return try {
                sut.fetchVisits(businessId, since)
            } finally {
                client.close()
            }
        }
    }

    private fun response(
        full: Boolean = true,
        visitsFrom: LocalDate? = null,
        currency: String = "EUR",
        scale: Int = 2,
        clients: List<AnalyticsClientVisitsRemote> = emptyList(),
    ): AnalyticsVisitsRemote {
        return AnalyticsVisitsRemote(
            currency = currency,
            scale = scale,
            full = full,
            visitsFrom = visitsFrom,
            syncToken = "t2",
            employeeIds = listOf(firstEmployeeId, secondEmployeeId),
            clients = clients,
            scheduledClientIds = listOf(boris),
        )
    }

    @Test
    fun `downloads every visit from the documented endpoint without a token`() = runUnitTest {
        given()
        val fixture = Fixture(response())

        whenn()
        fixture.fetch()

        then()
        val request = fixture.requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals(
            "/api/appointments/analytics/${fixture.businessId}/visits",
            request.url.encodedPath,
        )
        assertFalse(request.url.parameters.contains("since"))
    }

    @Test
    fun `sends the sync token as since`() = runUnitTest {
        given()
        val fixture = Fixture(response())

        whenn()
        fixture.fetch(since = "t1")

        then()
        assertEquals("t1", fixture.requests.single().url.parameters["since"])
    }

    @Test
    fun `dates each visit by adding up the client's day deltas from 1970`() = runUnitTest {
        given()
        val visits = listOf(
            AnalyticsVisitRemote(20790, 1, AnalyticsVisitStatusRemote.COMPLETED, 4500, true),
            AnalyticsVisitRemote(3, 0, AnalyticsVisitStatusRemote.NO_SHOW, 0, false),
        )
        val fixture = Fixture(response(clients = listOf(AnalyticsClientVisitsRemote(anna, visits))))

        whenn()
        val result = fixture.fetch().visits

        then()
        assertEquals(
            listOf(
                AnalyticsVisit(
                    clientId = anna,
                    day = LocalDate(2026, 12, 3),
                    employeeId = secondEmployeeId,
                    status = AnalyticsVisitStatus.COMPLETED,
                    finalPrice = Money(4500L, Money.SupportedCurrency.EUR),
                    hasAccount = true,
                ),
                AnalyticsVisit(
                    clientId = anna,
                    day = LocalDate(2026, 12, 6),
                    employeeId = firstEmployeeId,
                    status = AnalyticsVisitStatus.NO_SHOW,
                    finalPrice = Money(0L, Money.SupportedCurrency.EUR),
                    hasAccount = false,
                ),
            ),
            result,
        )
    }

    @Test
    fun `starts every client's day deltas from 1970 again`() = runUnitTest {
        given()
        val clients = listOf(
            AnalyticsClientVisitsRemote(
                anna,
                listOf(
                    AnalyticsVisitRemote(20790, 0, AnalyticsVisitStatusRemote.COMPLETED, 0, false),
                ),
            ),
            AnalyticsClientVisitsRemote(
                boris,
                listOf(
                    AnalyticsVisitRemote(20791, 0, AnalyticsVisitStatusRemote.COMPLETED, 0, false),
                ),
            ),
        )
        val fixture = Fixture(response(clients = clients))

        whenn()
        val result = fixture.fetch().visits.map { it.clientId to it.day }

        then()
        assertEquals(
            listOf(anna to LocalDate(2026, 12, 3), boris to LocalDate(2026, 12, 4)),
            result,
        )
    }

    @Test
    fun `converts prices of a currency without minor units to cents`() = runUnitTest {
        given()
        val visit = AnalyticsVisitRemote(20790, 0, AnalyticsVisitStatusRemote.COMPLETED, 450, false)
        val remote = response(
            currency = "UAH",
            scale = 0,
            clients = listOf(AnalyticsClientVisitsRemote(anna, listOf(visit))),
        )
        val fixture = Fixture(remote)

        whenn()
        val result = fixture.fetch().visits.single().finalPrice

        then()
        assertEquals(Money(450_00L, Money.SupportedCurrency.UAH), result)
    }

    @Test
    fun `replaces from the date the server gives on an incremental response`() = runUnitTest {
        given()
        val fixture = Fixture(response(full = false, visitsFrom = LocalDate(2026, 12, 2)))

        whenn()
        val result = fixture.fetch(since = "t1")

        then()
        assertEquals(
            AnalyticsVisitChanges(LocalDate(2026, 12, 2), "t2", emptyList(), setOf(boris)),
            result,
        )
    }

    @Test
    fun `replaces everything on a full response`() = runUnitTest {
        given()
        val fixture = Fixture(response(full = true, visitsFrom = LocalDate(2026, 12, 2)))

        whenn()
        val result = fixture.fetch(since = "t1")

        then()
        assertEquals(null, result.replacesFrom)
    }
}
