package me.bookk.feature.analytics.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAnalyticsDayCacheTest {
    private val clients = mutableListOf<HttpClient>()
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        clients.forEach { it.close() }
        Dispatchers.resetMain()
    }

    private inner class Fixture {
        val businessId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
        val client = HttpClient(MockEngine { error("Cache operations must not use the network") })
            .also { clients.add(it) }
        val dao = FakeAnalyticsDayDao()
        val sut = CommonAnalyticsDayDataSource(client, dao)

        suspend fun replace(from: LocalDate, to: LocalDate, vararg days: LocalDate) {
            sut.replaceDaysInDb(
                businessId,
                from,
                to,
                days.map { stubAnalyticsDay(it) },
                days.map { stubSyncedDay(it) },
            )
        }
    }

    private fun date(day: Int): LocalDate {
        return LocalDate(2026, 12, day)
    }

    @Test
    fun `restores a saved day with every figure`() = runUnitTest {
        given()
        val fixture = Fixture()
        val day = stubAnalyticsDay(date(3))
        fixture.sut.replaceDaysInDb(
            fixture.businessId,
            date(1),
            date(7),
            listOf(day),
            emptyList(),
        )

        whenn()
        val restored = fixture.sut.observeDaysInDb(fixture.businessId, date(1), date(7)).first()

        then()
        assertEquals(listOf(day), restored)
    }

    @Test
    fun `restores a day without the figures it did not have`() = runUnitTest {
        given()
        val fixture = Fixture()
        val day = stubAnalyticsDay(date(3)).copy(fromNow = null, requests = null)
        fixture.sut.replaceDaysInDb(
            fixture.businessId,
            date(1),
            date(7),
            listOf(day),
            emptyList(),
        )

        whenn()
        val restored = fixture.sut.observeDaysInDb(fixture.businessId, date(1), date(7)).first()

        then()
        assertEquals(listOf(day), restored)
    }

    @Test
    fun `restores the synced days of the range`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(date(1), date(7), date(2), date(9))

        whenn()
        val synced = fixture.sut.getSyncedDaysInDb(fixture.businessId, date(1), date(7))

        then()
        assertEquals(listOf(stubSyncedDay(date(2))), synced)
    }

    @Test
    fun `replacing a range keeps the days outside it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(date(1), date(14), date(2), date(10))

        whenn()
        fixture.replace(date(8), date(14), date(12))

        then()
        val days = fixture.sut.observeDaysInDb(fixture.businessId, date(1), date(14)).first()
        assertEquals(listOf(date(2), date(12)), days.map { it.day })
        val synced = fixture.sut.observeSyncedDaysInDb(
            fixture.businessId,
            date(1),
            date(14),
        ).first()
        assertEquals(listOf(date(2), date(12)), synced.map { it.day })
    }

    @Test
    fun `logout clears every saved day`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(date(1), date(7), date(2))

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertEquals(
            emptyList(),
            fixture.sut.observeDaysInDb(fixture.businessId, date(1), date(7)).first(),
        )
        assertEquals(
            emptyList(),
            fixture.sut.getSyncedDaysInDb(fixture.businessId, date(1), date(7)),
        )
    }
}
