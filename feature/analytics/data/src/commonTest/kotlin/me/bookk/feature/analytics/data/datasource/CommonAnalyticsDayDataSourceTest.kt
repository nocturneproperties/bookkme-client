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
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.data.remote.model.AnalyticsBucketRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsDayRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsDaysRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsFromNowRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsRequestTotalsRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsServiceTotalRemote
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAnalyticsDayDataSourceTest {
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
        response: AnalyticsDaysRemote,
    ) {
        val businessId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
        val requests = mutableListOf<HttpRequestData>()
        val client = HttpClient(
            MockEngine {
                requests += it
                respond(
                    dataSerializer.encodeToByteArray(AnalyticsDaysRemote.serializer(), response),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        val sut = CommonAnalyticsDayDataSource(client, FakeAnalyticsDayDao())

        suspend fun fetch(): List<AnalyticsDay> {
            return try {
                sut.fetchDays(businessId, LocalDate(2026, 12, 1), LocalDate(2026, 12, 7))
            } finally {
                client.close()
            }
        }
    }

    private val day = LocalDate(2026, 12, 3)
    private val employeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e1")

    private fun remoteDay(
        fromNow: AnalyticsFromNowRemote? = AnalyticsFromNowRemote(90, 6000, 2),
        requests: AnalyticsRequestTotalsRemote? = AnalyticsRequestTotalsRemote(
            created = 4,
            expired = 1,
        ),
    ): AnalyticsDayRemote {
        return AnalyticsDayRemote(
            day = day,
            employeeId = employeeId,
            completed = 3,
            cancelled = 1,
            noShow = 1,
            unresolved = 2,
            scheduled = 4,
            earned = 15000,
            lost = 4000,
            scheduledValue = 20000,
            upsellValue = 1500,
            upsellVisits = 1,
            bookedMinutes = 300,
            fromNow = fromNow,
            onlineCount = 5,
            lastMinuteCancellations = 1,
            leadTimeDays = listOf(AnalyticsBucketRemote(0, 2), AnalyticsBucketRemote(61, 1)),
            completedByHour = listOf(AnalyticsBucketRemote(9, 1), AnalyticsBucketRemote(14, 2)),
            services = listOf(AnalyticsServiceTotalRemote(stubServiceId, 3, 13500)),
            requests = requests,
        )
    }

    @Test
    fun `reads the days of the range from the documented endpoint`() = runUnitTest {
        given()
        val fixture = Fixture(AnalyticsDaysRemote("EUR", 2, emptyList()))

        whenn()
        fixture.fetch()

        then()
        val request = fixture.requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals(
            "/api/appointments/analytics/${fixture.businessId}/days",
            request.url.encodedPath,
        )
        assertEquals("2026-12-01", request.url.parameters["from"])
        assertEquals("2026-12-07", request.url.parameters["to"])
    }

    @Test
    fun `maps every figure of a day`() = runUnitTest {
        given()
        val fixture = Fixture(AnalyticsDaysRemote("EUR", 2, listOf(remoteDay())))

        whenn()
        val days = fixture.fetch()

        then()
        assertEquals(listOf(stubAnalyticsDay(day, employeeId)), days)
    }

    @Test
    fun `keeps a day without request totals or bookings from now without them`() = runUnitTest {
        given()
        val remote = remoteDay(fromNow = null, requests = null)
        val fixture = Fixture(AnalyticsDaysRemote("EUR", 2, listOf(remote)))

        whenn()
        val result = fixture.fetch().single()

        then()
        assertEquals(null, result.fromNow)
        assertEquals(null, result.requests)
    }

    @Test
    fun `converts amounts of a currency without minor units to cents`() = runUnitTest {
        given()
        val fixture = Fixture(AnalyticsDaysRemote("UAH", 0, listOf(remoteDay())))

        whenn()
        val result = fixture.fetch().single()

        then()
        assertEquals(15000_00L, result.earned.value)
        assertEquals("UAH", result.earned.currencyType.code)
        assertEquals(13500_00L, result.services.single().revenue.value)
    }

    @Test
    fun `converts amounts with three minor digits to cents`() = runUnitTest {
        given()
        val fixture = Fixture(AnalyticsDaysRemote("EUR", 3, listOf(remoteDay())))

        whenn()
        val result = fixture.fetch().single()

        then()
        assertEquals(1500L, result.earned.value)
        assertEquals(600L, result.fromNow?.scheduledValue?.value)
    }
}
