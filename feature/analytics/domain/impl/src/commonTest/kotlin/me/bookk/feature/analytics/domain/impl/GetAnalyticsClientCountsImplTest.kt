package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.datasource.AnalyticsErrorCodes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class GetAnalyticsClientCountsImplTest {

    private val now = Instant.parse("2026-12-12T12:00:00Z")
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val decemberKey = FakeAnalyticsClientCountsDataSource.Key(
        stubBusinessId,
        LocalDate(2026, 12, 1),
        LocalDate(2026, 12, 31),
    )
    private val counts = AnalyticsClientCounts(
        newOnline = 3,
        newByTeam = 2,
        withAccount = 40,
        withoutAccount = 25,
    )

    private inner class Fixture {
        val dataSource = FakeAnalyticsClientCountsDataSource()
        val clock = object : Clock {
            override fun now(): Instant {
                return this@GetAnalyticsClientCountsImplTest.now
            }
        }
        val sut = GetAnalyticsClientCountsImpl(dataSource, clock)
    }

    @Test
    fun `emits the counts stored for the period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(decemberKey, counts, now)

        whenn()
        val result = fixture.sut.flow(stubBusinessId, december).first()

        then()
        assertEquals(counts, result)
    }

    @Test
    fun `emits nothing for a period never fetched`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.flow(stubBusinessId, december).first()

        then()
        assertNull(result)
    }

    @Test
    fun `fetches the period's first to last day and stores the answer`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteCounts = { counts }

        whenn()
        fixture.sut.refresh(stubBusinessId, december, force = false)

        then()
        assertEquals(listOf(decemberKey), fixture.dataSource.fetches)
        assertEquals(counts, fixture.dataSource.stored(decemberKey)?.counts)
        assertEquals(now, fixture.dataSource.stored(decemberKey)?.fetchedAt)
    }

    @Test
    fun `does not fetch again within 10 minutes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(decemberKey, counts, now - 9.minutes)

        whenn()
        fixture.sut.refresh(stubBusinessId, december, force = false)

        then()
        assertEquals(emptyList(), fixture.dataSource.fetches)
    }

    @Test
    fun `fetches again 10 minutes after the last fetch`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(decemberKey, counts, now - 10.minutes)

        whenn()
        fixture.sut.refresh(stubBusinessId, december, force = false)

        then()
        assertEquals(listOf(decemberKey), fixture.dataSource.fetches)
    }

    @Test
    fun `fetches within 10 minutes when forced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(decemberKey, counts, now - 1.minutes)

        whenn()
        fixture.sut.refresh(stubBusinessId, december, force = true)

        then()
        assertEquals(listOf(decemberKey), fixture.dataSource.fetches)
    }

    @Test
    fun `reports access denied when the caller is not the owner`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteCounts = {
            throw Error.BusinessError(AnalyticsErrorCodes.BUSINESS_ANALYTICS_ACCESS_DENIED, "")
        }

        whenn()
        val result = runCatching { fixture.sut.refresh(stubBusinessId, december, force = false) }

        then()
        assertFailsWith<GetAnalyticsClientCounts.Error.AccessDenied> { result.getOrThrow() }
    }

    @Test
    fun `keeps the stored counts when a fetch fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(decemberKey, counts, now - 1.minutes)
        fixture.dataSource.remoteCounts = { throw Error.NotFound(IllegalStateException()) }

        whenn()
        val result = runCatching { fixture.sut.refresh(stubBusinessId, december, force = true) }

        then()
        assertFailsWith<Error.NotFound> { result.getOrThrow() }
        assertEquals(counts, fixture.dataSource.stored(decemberKey)?.counts)
    }
}
