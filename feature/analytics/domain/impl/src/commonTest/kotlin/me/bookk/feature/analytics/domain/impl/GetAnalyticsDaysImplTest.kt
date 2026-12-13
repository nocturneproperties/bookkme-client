package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import me.bookk.feature.analytics.domain.datasource.AnalyticsErrorCodes
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetAnalyticsDaysImplTest {

    private val businessId = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
    private val now = Instant.parse("2026-12-10T12:00:00Z")

    private inner class Fixture(
        val now: Instant = this@GetAnalyticsDaysImplTest.now,
        timeZone: String = "UTC",
    ) {
        val dataSource = FakeAnalyticsDayDataSource()
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(businessId) } returns flowOf(
                AppointmentSettings.stub(businessId).copy(timeZone = TimeZone.of(timeZone)),
            )
        }
        val clock = object : Clock {
            override fun now(): Instant {
                return now
            }
        }
        val sut = GetAnalyticsDaysImpl(dataSource, getAppointmentSettings, clock)

        fun fetchedRanges(): List<ClosedRange<LocalDate>> {
            return dataSource.fetches.map { it.from..it.to }
        }

        fun syncedDay(day: LocalDate): AnalyticsSyncedDay {
            return dataSource.storedSyncedDays.single { it.day == day }
        }
    }

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    @Test
    fun `emits the stored days and synced days of the range`() = runUnitTest {
        given()
        val fixture = Fixture()
        val inRange = stubAnalyticsDay(date(12, 3))
        val synced = stubSyncedDay(date(12, 3), now)
        fixture.dataSource.store(
            days = listOf(inRange, stubAnalyticsDay(date(11, 30))),
            syncedDays = listOf(synced, stubSyncedDay(date(11, 30), now)),
        )

        whenn()
        val result = fixture.sut.flow(businessId, date(12, 1), date(12, 7)).first()

        then()
        assertEquals(AnalyticsDays(listOf(inRange), listOf(synced)), result)
    }

    @Test
    fun `fetches every day of a range never synced`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId, date(12, 1), date(12, 7), force = false)

        then()
        assertEquals(listOf(date(12, 1)..date(12, 7)), fixture.fetchedRanges())
        assertEquals(businessId, fixture.dataSource.fetches.single().businessId)
    }

    @Test
    fun `does not fetch a day fetched more than eight days after it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val november = (1..30).map { stubSyncedDay(date(11, it), now - 30.minutes) }
        fixture.dataSource.store(emptyList(), november)

        whenn()
        fixture.sut.refresh(businessId, date(11, 1), date(11, 30), force = true)

        then()
        assertEquals(emptyList(), fixture.fetchedRanges())
    }

    @Test
    fun `fetches a day fetched eight days after it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(emptyList(), listOf(stubSyncedDay(date(12, 2), now - 30.minutes)))

        whenn()
        fixture.sut.refresh(businessId, date(12, 2), date(12, 2), force = false)

        then()
        assertEquals(listOf(date(12, 2)..date(12, 2)), fixture.fetchedRanges())
    }

    @Test
    fun `fetches from the first to the last day that is not final in one span`() = runUnitTest {
        given()
        val fixture = Fixture()
        val savedWhileRecent = Instant.parse("2026-11-06T12:00:00Z")
        val synced = (1..7).map { day ->
            stubSyncedDay(date(11, day), if (day == 4) savedWhileRecent else now - 30.minutes)
        }
        fixture.dataSource.store(emptyList(), synced)

        whenn()
        fixture.sut.refresh(businessId, date(11, 1), date(11, 10), force = false)

        then()
        assertEquals(listOf(date(11, 4)..date(11, 10)), fixture.fetchedRanges())
    }

    @Test
    fun `skips days that are not final and were fetched less than ten minutes ago`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(
            emptyList(),
            (3..9).map {
                stubSyncedDay(
                    date(12, it),
                    now - 9.minutes,
                )
            },
        )

        whenn()
        fixture.sut.refresh(businessId, date(12, 3), date(12, 9), force = false)

        then()
        assertEquals(emptyList(), fixture.fetchedRanges())
    }

    @Test
    fun `fetches days that are not final once ten minutes have passed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(
            emptyList(),
            (3..9).map {
                stubSyncedDay(
                    date(12, it),
                    now - 10.minutes,
                )
            },
        )

        whenn()
        fixture.sut.refresh(businessId, date(12, 3), date(12, 9), force = false)

        then()
        assertEquals(listOf(date(12, 3)..date(12, 9)), fixture.fetchedRanges())
    }

    @Test
    fun `forced refresh fetches days that are not final at once`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.store(
            emptyList(),
            (3..9).map {
                stubSyncedDay(
                    date(12, it),
                    now - 1.minutes,
                )
            },
        )

        whenn()
        fixture.sut.refresh(businessId, date(12, 3), date(12, 9), force = true)

        then()
        assertEquals(listOf(date(12, 3)..date(12, 9)), fixture.fetchedRanges())
    }

    @Test
    fun `loads a long range in chunks of at most 92 days`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId, date(1, 1), date(12, 31), force = false)

        then()
        assertEquals(
            listOf(
                date(1, 1)..date(4, 2),
                date(4, 3)..date(7, 3),
                date(7, 4)..date(10, 3),
                date(10, 4)..date(12, 31),
            ),
            fixture.fetchedRanges(),
        )
    }

    @Test
    fun `replaces the stored rows of the fetched range`() = runUnitTest {
        given()
        val fixture = Fixture()
        val stale = stubAnalyticsDay(date(12, 2), employeeId = Uuid.random())
        val outside = stubAnalyticsDay(date(11, 20))
        fixture.dataSource.store(listOf(stale, outside), emptyList())
        val fresh = stubAnalyticsDay(date(12, 3))
        fixture.dataSource.remoteDays = listOf(fresh)

        whenn()
        fixture.sut.refresh(businessId, date(12, 1), date(12, 7), force = false)

        then()
        assertEquals(listOf(outside, fresh), fixture.dataSource.storedDays)
    }

    @Test
    fun `marks every fetched day as synced at the time of the fetch`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId, date(12, 1), date(12, 7), force = false)

        then()
        val synced = fixture.dataSource.storedSyncedDays
        assertEquals((1..7).map { date(12, it) }, synced.map { it.day })
        assertEquals(listOf(now), synced.map { it.fetchedAt }.distinct())
    }

    @Test
    fun `tells final days by the date of the fetch in the time zone of the business`() =
        runUnitTest {
            given()
            val fixture = Fixture(Instant.parse("2026-12-10T23:30:00Z"), timeZone = "Europe/Kyiv")
            val fetchedAt = Instant.parse("2026-12-10T23:00:00Z")
            fixture.dataSource.store(emptyList(), listOf(stubSyncedDay(date(12, 2), fetchedAt)))

            whenn()
            fixture.sut.refresh(businessId, date(12, 2), date(12, 2), force = true)

            then()
            assertEquals(emptyList(), fixture.fetchedRanges())
        }

    @Test
    fun `saves a day without rows from the last sixty days with request data`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId, date(10, 11), date(10, 11), force = false)

        then()
        assertEquals(true, fixture.syncedDay(date(10, 11)).hasRequestData)
    }

    @Test
    fun `saves a day without rows older than sixty days without request data`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId, date(10, 10), date(10, 10), force = false)

        then()
        assertEquals(false, fixture.syncedDay(date(10, 10)).hasRequestData)
    }

    @Test
    fun `saves a day whose rows carry no request totals without request data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteDays = listOf(stubAnalyticsDay(date(12, 5), requests = null))

        whenn()
        fixture.sut.refresh(businessId, date(12, 5), date(12, 5), force = false)

        then()
        assertEquals(false, fixture.syncedDay(date(12, 5)).hasRequestData)
    }

    @Test
    fun `saves a day whose rows carry request totals with request data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.remoteDays = listOf(stubAnalyticsDay(date(12, 5)))

        whenn()
        fixture.sut.refresh(businessId, date(12, 5), date(12, 5), force = false)

        then()
        assertEquals(true, fixture.syncedDay(date(12, 5)).hasRequestData)
    }

    @Test
    fun `keeps the chunks saved before a failed one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.fetchErrors = mapOf(date(4, 3) to Error.NoConnectionError(Exception()))

        whenn()
        runCatching { fixture.sut.refresh(businessId, date(1, 1), date(6, 30), force = false) }

        then()
        val synced = fixture.dataSource.storedSyncedDays.map { it.day }
        assertEquals(date(1, 1), synced.first())
        assertEquals(date(4, 2), synced.last())
    }

    @Test
    fun `reports access denied when the caller may not read the analytics`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.fetchErrors = mapOf(
            date(12, 1) to
                Error.BusinessError(AnalyticsErrorCodes.ANALYTICS_ACCESS_DENIED, "denied"),
        )

        whenn()
        val result = runCatching {
            fixture.sut.refresh(businessId, date(12, 1), date(12, 7), force = false)
        }

        then()
        assertFailsWith<GetAnalyticsDays.Error.AccessDenied> { result.getOrThrow() }
    }

    @Test
    fun `passes other business errors on`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.fetchErrors = mapOf(date(12, 1) to Error.BusinessError(300037, "range"))

        whenn()
        val result = runCatching {
            fixture.sut.refresh(businessId, date(12, 1), date(12, 7), force = false)
        }

        then()
        assertFailsWith<Error.BusinessError> { result.getOrThrow() }
    }
}
