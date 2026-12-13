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
import me.bookk.database.entity.AnalyticsScheduledClientEntity
import me.bookk.database.entity.AnalyticsVisitEntity
import me.bookk.database.entity.AnalyticsVisitSyncEntity
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AnalyticsVisitDaoTest {

    private val databases = mutableListOf<BusinessDatabase>()
    private val anna = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val boris = Uuid.parse("00000000-0000-0000-0000-000000000002")
    private val fetchedAt = Instant.parse("2026-12-10T12:00:00Z")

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
        val sut = database.analyticsVisitDao()

        suspend fun replace(
            from: LocalDate?,
            vararg days: LocalDate,
            scheduled: List<Uuid> = emptyList(),
            token: String = "t",
            businessId: Uuid = this.businessId,
        ) {
            sut.replaceVisits(
                businessId = businessId,
                from = from,
                visits = days.map { visit(it, businessId) },
                scheduledClients = scheduled.map { AnalyticsScheduledClientEntity(businessId, it) },
                sync = AnalyticsVisitSyncEntity(businessId, token, fetchedAt),
            )
        }

        suspend fun storedDays(businessId: Uuid = this.businessId): List<LocalDate> {
            return sut.observeVisits(businessId).first().map { it.day }
        }
    }

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    private fun visit(day: LocalDate, businessId: Uuid): AnalyticsVisitEntity {
        return AnalyticsVisitEntity(
            businessId = businessId,
            clientId = anna,
            day = day,
            employeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e1"),
            status = "COMPLETED",
            currency = "EUR",
            finalPrice = 5000L,
            hasAccount = true,
        )
    }

    @Test
    fun `replaces only the visits from the given date on`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(null, date(11, 20), date(12, 2), date(12, 5))

        whenn()
        fixture.replace(date(12, 2), date(12, 3))

        then()
        assertEquals(listOf(date(11, 20), date(12, 3)), fixture.storedDays())
    }

    @Test
    fun `replaces every visit without a date`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(null, date(1, 5), date(12, 2))

        whenn()
        fixture.replace(null, date(3, 1))

        then()
        assertEquals(listOf(date(3, 1)), fixture.storedDays())
    }

    @Test
    fun `keeps other businesses' visits`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusinessId = Uuid.random()
        fixture.replace(null, date(12, 2), businessId = otherBusinessId)

        whenn()
        fixture.replace(null, date(12, 3))

        then()
        assertEquals(listOf(date(12, 2)), fixture.storedDays(otherBusinessId))
    }

    @Test
    fun `replaces the scheduled clients and the sync token`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(null, scheduled = listOf(anna, boris), token = "t1")

        whenn()
        fixture.replace(date(12, 2), scheduled = listOf(boris), token = "t2")

        then()
        assertEquals(
            listOf(boris),
            fixture.sut.observeScheduledClientIds(fixture.businessId).first(),
        )
        assertEquals("t2", fixture.sut.getSync(fixture.businessId)?.syncToken)
        assertEquals(fetchedAt, fixture.sut.observeSync(fixture.businessId).first()?.fetchedAt)
    }

    @Test
    fun `clears every business's visits, scheduled clients and syncs`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.replace(null, date(12, 2), scheduled = listOf(anna))

        whenn()
        fixture.sut.clear()

        then()
        assertEquals(emptyList(), fixture.storedDays())
        assertEquals(emptyList(), fixture.sut.observeScheduledClientIds(fixture.businessId).first())
        assertNull(fixture.sut.getSync(fixture.businessId))
    }
}
