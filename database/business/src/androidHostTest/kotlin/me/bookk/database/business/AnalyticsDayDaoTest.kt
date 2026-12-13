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
import me.bookk.database.entity.AnalyticsBucketKind
import me.bookk.database.entity.AnalyticsDayBucketEntity
import me.bookk.database.entity.AnalyticsDayEntity
import me.bookk.database.entity.AnalyticsDayServiceEntity
import me.bookk.database.entity.AnalyticsRequestColumns
import me.bookk.database.entity.AnalyticsSyncedDayEntity
import me.bookk.database.relation.AnalyticsDayLocal
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AnalyticsDayDaoTest {

    private val databases = mutableListOf<BusinessDatabase>()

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
        val sut = database.analyticsDayDao()

        suspend fun replace(
            from: LocalDate,
            to: LocalDate,
            days: List<AnalyticsDayLocal>,
            businessId: Uuid = this.businessId,
        ) {
            sut.replaceRange(businessId, from, to, days, (from..to).syncedDays(businessId))
        }

        suspend fun storedDays(
            from: LocalDate = date(1),
            to: LocalDate = date(31),
            businessId: Uuid = this.businessId,
        ): List<AnalyticsDayLocal> {
            return sut.observeDays(businessId, from, to).first()
        }

        fun day(
            day: LocalDate,
            employeeId: Uuid = Uuid.random(),
            businessId: Uuid = this.businessId,
            requests: AnalyticsRequestColumns? = null,
        ): AnalyticsDayLocal {
            return AnalyticsDayLocal(
                entity = AnalyticsDayEntity(
                    businessId = businessId,
                    employeeId = employeeId,
                    day = day,
                    completed = 2,
                    cancelled = 1,
                    noShow = 0,
                    unresolved = 0,
                    scheduled = 0,
                    currency = "EUR",
                    earned = 9000,
                    lost = 3000,
                    scheduledValue = 0,
                    upsellValue = 0,
                    upsellVisits = 0,
                    bookedMinutes = 120,
                    onlineCount = 1,
                    lastMinuteCancellations = 0,
                    fromNow = null,
                    requests = requests,
                ),
                buckets = listOf(
                    AnalyticsDayBucketEntity(
                        businessId,
                        employeeId,
                        day,
                        AnalyticsBucketKind.COMPLETED_BY_HOUR,
                        10,
                        2,
                    ),
                ),
                services = listOf(
                    AnalyticsDayServiceEntity(businessId, employeeId, day, Uuid.random(), 2, 9000),
                ),
            )
        }

        private fun ClosedRange<LocalDate>.syncedDays(
            businessId: Uuid,
        ): List<AnalyticsSyncedDayEntity> {
            return (start.day..endInclusive.day).map {
                AnalyticsSyncedDayEntity(
                    businessId = businessId,
                    day = date(it),
                    fetchedAt = Instant.parse("2026-12-10T12:00:00Z"),
                    hasRequestData = true,
                )
            }
        }
    }

    private fun date(day: Int): LocalDate {
        return LocalDate(2026, 12, day)
    }

    private fun AnalyticsDayLocal.summary(): Triple<Uuid, LocalDate, Pair<Int, Int>> {
        return Triple(entity.employeeId, entity.day, buckets.size to services.size)
    }

    @Test
    fun `reads each day with its own buckets and services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employeeId = Uuid.random()
        val first = fixture.day(date(3), employeeId)
        val second = fixture.day(date(4), employeeId)

        whenn()
        fixture.replace(date(1), date(7), listOf(first, second))

        then()
        val stored = fixture.storedDays()
        assertEquals(listOf(first.summary(), second.summary()), stored.map { it.summary() })
        assertEquals(first.services.single().serviceId, stored.first().services.single().serviceId)
        assertEquals(second.services.single().serviceId, stored.last().services.single().serviceId)
    }

    @Test
    fun `reads only the days of the asked range`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(date(1), date(7), listOf(fixture.day(date(2)), fixture.day(date(6))))

        whenn()
        val stored = fixture.storedDays(date(3), date(7))

        then()
        assertEquals(listOf(date(6)), stored.map { it.entity.day })
    }

    @Test
    fun `replacing a range removes its old rows and their children`() = runUnitTest {
        given()
        val fixture = Fixture()
        val kept = fixture.day(date(1))
        fixture.replace(date(1), date(7), listOf(kept, fixture.day(date(3)), fixture.day(date(5))))
        val fresh = fixture.day(date(4))

        whenn()
        fixture.replace(date(2), date(7), listOf(fresh))

        then()
        assertEquals(
            listOf(kept.summary(), fresh.summary()),
            fixture.storedDays().map {
                it.summary()
            },
        )
    }

    @Test
    fun `replacing a range keeps the rows of other businesses`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusiness = Uuid.random()
        val other = fixture.day(date(3), businessId = otherBusiness)
        fixture.replace(date(1), date(7), listOf(other), otherBusiness)

        whenn()
        fixture.replace(date(1), date(7), emptyList())

        then()
        assertEquals(
            listOf(other.summary()),
            fixture.storedDays(businessId = otherBusiness).map {
                it.summary()
            },
        )
    }

    @Test
    fun `stores the synced days of the replaced range`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.replace(date(1), date(3), emptyList())

        then()
        val synced = fixture.sut.getSyncedDays(fixture.businessId, date(1), date(31))
        assertEquals(listOf(date(1), date(2), date(3)), synced.map { it.day })
    }

    @Test
    fun `keeps a day without request totals without them`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.replace(date(1), date(1), listOf(fixture.day(date(1), requests = null)))

        then()
        assertNull(fixture.storedDays().single().entity.requests)
    }

    @Test
    fun `clear removes every day and synced day`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(date(1), date(7), listOf(fixture.day(date(3))))

        whenn()
        fixture.sut.clear()

        then()
        assertEquals(emptyList(), fixture.storedDays())
        assertEquals(emptyList(), fixture.sut.getSyncedDays(fixture.businessId, date(1), date(31)))
    }
}
