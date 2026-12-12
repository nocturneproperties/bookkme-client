package me.bookk.database.business

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.business.migration.prepareSqliteTestDriver
import me.bookk.database.entity.AnalyticsClientCountsEntity
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AnalyticsClientCountsDaoTest {

    private val databases = mutableListOf<BusinessDatabase>()
    private val december = LocalDate(2026, 12, 1) to LocalDate(2026, 12, 31)
    private val november = LocalDate(2026, 11, 1) to LocalDate(2026, 11, 30)

    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    @AfterTest
    fun tearDown() {
        databases.forEach { it.close() }
    }

    private inner class Fixture {
        val businessId = Uuid.random()
        val database = Room.inMemoryDatabaseBuilder<BusinessDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
            .also { databases += it }
        val sut = database.analyticsClientCountsDao()

        fun counts(
            period: Pair<LocalDate, LocalDate>,
            newOnline: Int,
        ): AnalyticsClientCountsEntity {
            return AnalyticsClientCountsEntity(
                businessId = businessId,
                periodStart = period.first,
                periodEnd = period.second,
                newOnline = newOnline,
                newByTeam = 0,
                withAccount = 0,
                withoutAccount = 0,
                fetchedAt = Instant.parse("2026-12-12T12:00:00Z"),
            )
        }

        suspend fun newOnline(period: Pair<LocalDate, LocalDate>): Int? {
            return sut.observeCounts(businessId, period.first, period.second).first()?.newOnline
        }
    }

    @Test
    fun `replaces the counts stored for the same period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.replaceCounts(fixture.counts(december, newOnline = 1))

        whenn()
        fixture.sut.replaceCounts(fixture.counts(december, newOnline = 2))

        then()
        assertEquals(2, fixture.newOnline(december))
    }

    @Test
    fun `keeps the counts of each period apart`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.replaceCounts(fixture.counts(november, newOnline = 1))

        whenn()
        fixture.sut.replaceCounts(fixture.counts(december, newOnline = 2))

        then()
        assertEquals(1, fixture.newOnline(november))
        assertEquals(2, fixture.newOnline(december))
    }
}
