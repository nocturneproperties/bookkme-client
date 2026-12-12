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
import library.money.api.Money
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitSync
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAnalyticsVisitCacheTest {
    private val clients = mutableListOf<HttpClient>()
    private val testDispatcher = UnconfinedTestDispatcher()
    private val anna = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val fetchedAt = Instant.parse("2026-12-10T12:00:00Z")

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
        val sut = CommonAnalyticsVisitDataSource(client, FakeAnalyticsVisitDao())

        suspend fun save(vararg visits: AnalyticsVisit, scheduled: Set<Uuid> = emptySet()) {
            sut.saveVisitChangesInDb(
                businessId,
                AnalyticsVisitChanges(null, "t1", visits.toList(), scheduled),
                fetchedAt,
            )
        }
    }

    private val visit = AnalyticsVisit(
        clientId = anna,
        day = LocalDate(2026, 12, 3),
        employeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e1"),
        status = AnalyticsVisitStatus.NO_SHOW,
        finalPrice = Money(4500L, Money.SupportedCurrency.UAH),
        hasAccount = true,
    )

    @Test
    fun `restores a saved visit`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.save(visit)

        whenn()
        val restored = fixture.sut.observeVisitsInDb(fixture.businessId).first()

        then()
        assertEquals(listOf(visit), restored)
    }

    @Test
    fun `restores the scheduled clients and the sync`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.save(scheduled = setOf(anna))

        whenn()
        val scheduled = fixture.sut.observeScheduledClientIdsInDb(fixture.businessId).first()
        val sync = fixture.sut.getVisitSyncInDb(fixture.businessId)

        then()
        assertEquals(setOf(anna), scheduled)
        assertEquals(AnalyticsVisitSync("t1", fetchedAt), sync)
        assertEquals(sync, fixture.sut.observeVisitSyncInDb(fixture.businessId).first())
    }

    @Test
    fun `clears everything on logout`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.save(visit, scheduled = setOf(anna))

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertEquals(emptyList(), fixture.sut.observeVisitsInDb(fixture.businessId).first())
        assertNull(fixture.sut.getVisitSyncInDb(fixture.businessId))
    }
}
