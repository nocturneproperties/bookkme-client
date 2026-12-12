package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitSync
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisits
import me.bookk.feature.analytics.domain.datasource.AnalyticsErrorCodes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetAnalyticsVisitsImplTest {

    private val businessId = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
    private val now = Instant.parse("2026-12-10T12:00:00Z")
    private val anna = stubClientId(1)

    private inner class Fixture {
        val dataSource = FakeAnalyticsVisitDataSource()
        val clock = object : Clock {
            override fun now(): Instant {
                return this@GetAnalyticsVisitsImplTest.now
            }
        }
        val sut = GetAnalyticsVisitsImpl(dataSource, clock)

        fun fetchedTokens(): List<String?> {
            return dataSource.fetches.map { it.since }
        }
    }

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    @Test
    fun `emits the stored visits and scheduled clients as synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        val visit = stubVisit(anna, date(12, 3))
        fixture.dataSource.store(listOf(visit), AnalyticsVisitSync("t1", now), setOf(anna))

        whenn()
        val result = fixture.sut.flow(businessId).first()

        then()
        assertEquals(AnalyticsVisits(listOf(visit), setOf(anna), isSynced = true), result)
    }

    @Test
    fun `emits no visits as not synced before the first download`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.flow(businessId).first()

        then()
        assertEquals(AnalyticsVisits(emptyList(), emptySet(), isSynced = false), result)
    }

    @Test
    fun `downloads the full history without a token the first time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val visit = stubVisit(anna, date(12, 3))
        fixture.dataSource.remoteChanges = {
            AnalyticsVisitChanges(null, "t1", listOf(visit), setOf(anna))
        }

        whenn()
        fixture.sut.refresh(businessId, force = false)

        then()
        assertEquals(
            listOf(FakeAnalyticsVisitDataSource.Fetch(businessId, null)),
            fixture.dataSource.fetches,
        )
        assertEquals(listOf(visit), fixture.dataSource.storedVisits)
        assertEquals(AnalyticsVisitSync("t1", now), fixture.dataSource.storedSync)
    }

    @Test
    fun `sends the stored token and replaces the visits from the date the server gives`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val old = stubVisit(anna, date(11, 20))
            val changed = stubVisit(anna, date(12, 2))
            val fresh = stubVisit(anna, date(12, 3))
            fixture.dataSource.store(
                listOf(old, changed),
                AnalyticsVisitSync("t1", now - 15.minutes),
            )
            fixture.dataSource.remoteChanges = {
                AnalyticsVisitChanges(date(12, 2), "t2", listOf(fresh), emptySet())
            }

            whenn()
            fixture.sut.refresh(businessId, force = false)

            then()
            assertEquals(listOf<String?>("t1"), fixture.fetchedTokens())
            assertEquals(listOf(old, fresh), fixture.dataSource.storedVisits)
            assertEquals(AnalyticsVisitSync("t2", now), fixture.dataSource.storedSync)
        }

    @Test
    fun `replaces everything when the server sends the full history`() = runUnitTest {
        given()
        val fixture = Fixture()
        val fresh = stubVisit(anna, date(3, 1))
        fixture.dataSource.store(
            listOf(stubVisit(stubClientId(2), date(1, 5))),
            AnalyticsVisitSync("t1", now - 15.minutes),
        )
        fixture.dataSource.remoteChanges = {
            AnalyticsVisitChanges(null, "t2", listOf(fresh), emptySet())
        }

        whenn()
        fixture.sut.refresh(businessId, force = false)

        then()
        assertEquals(listOf(fresh), fixture.dataSource.storedVisits)
    }

    @Test
    fun `does not download again within ten minutes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(emptyList(), AnalyticsVisitSync("t1", now - 9.minutes))

        whenn()
        fixture.sut.refresh(businessId, force = false)

        then()
        assertEquals(emptyList(), fixture.fetchedTokens())
    }

    @Test
    fun `downloads within ten minutes when forced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(emptyList(), AnalyticsVisitSync("t1", now - 1.minutes))

        whenn()
        fixture.sut.refresh(businessId, force = true)

        then()
        assertEquals(listOf<String?>("t1"), fixture.fetchedTokens())
    }

    @Test
    fun `downloads the full history again when the token is refused`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(emptyList(), AnalyticsVisitSync("stale", now - 15.minutes))
        fixture.dataSource.remoteChanges = { since ->
            if (since != null) {
                throw Error.BusinessError(AnalyticsErrorCodes.ANALYTICS_SYNC_TOKEN_INVALID, "token")
            }
            AnalyticsVisitChanges(null, "t2", emptyList(), emptySet())
        }

        whenn()
        fixture.sut.refresh(businessId, force = false)

        then()
        assertEquals(listOf("stale", null), fixture.fetchedTokens())
        assertEquals(AnalyticsVisitSync("t2", now), fixture.dataSource.storedSync)
    }

    @Test
    fun `maps a denied access to AccessDenied`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteChanges = {
            throw Error.BusinessError(AnalyticsErrorCodes.ANALYTICS_ACCESS_DENIED, "denied")
        }

        whenn()
        val result = runCatching { fixture.sut.refresh(businessId, force = false) }

        then()
        assertFailsWith<GetAnalyticsVisits.Error.AccessDenied> { result.getOrThrow() }
    }

    @Test
    fun `keeps the stored visits when the download fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val stored = stubVisit(anna, date(12, 3))
        fixture.dataSource.store(listOf(stored), AnalyticsVisitSync("t1", now - 15.minutes))
        fixture.dataSource.remoteChanges = { throw Error.BusinessError(300001, "other") }

        whenn()
        val result = runCatching { fixture.sut.refresh(businessId, force = false) }

        then()
        assertFailsWith<Error.BusinessError> { result.getOrThrow() }
        assertEquals(listOf(stored), fixture.dataSource.storedVisits)
        assertEquals(AnalyticsVisitSync("t1", now - 15.minutes), fixture.dataSource.storedSync)
    }

    @Test
    fun `does not retry a refused token on the first download`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteChanges = {
            throw Error.BusinessError(AnalyticsErrorCodes.ANALYTICS_SYNC_TOKEN_INVALID, "token")
        }

        whenn()
        val result = runCatching { fixture.sut.refresh(businessId, force = false) }

        then()
        assertFailsWith<Error.BusinessError> { result.getOrThrow() }
        assertEquals(listOf<String?>(null), fixture.fetchedTokens())
        assertNull(fixture.dataSource.storedSync)
    }
}
