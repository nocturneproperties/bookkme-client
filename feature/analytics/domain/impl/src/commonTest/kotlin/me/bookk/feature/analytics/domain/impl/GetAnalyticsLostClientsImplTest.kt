package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisits
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.clients.domain.api.ObserveCachedClients
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetAnalyticsLostClientsImplTest {

    private val now = Instant.parse("2026-12-19T12:00:00Z")
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val businessQuery =
        AnalyticsClientsQuery(stubBusinessId, december, AnalyticsScope.Business)
    private val anna = stubClientId(1)
    private val boris = stubClientId(2)
    private val otherEmployeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e2")

    private inner class Fixture {
        val visits = MutableStateFlow(AnalyticsVisits(emptyList(), emptySet(), isSynced = true))
        val settings = MutableStateFlow<AppointmentSettings?>(
            AppointmentSettings.stub(stubBusinessId).copy(timeZone = TimeZone.UTC),
        )
        val getAnalyticsVisits = mock<GetAnalyticsVisits> {
            every { flow(stubBusinessId) } returns visits
        }
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(stubBusinessId) } returns settings
        }
        val observeCachedClients = mock<ObserveCachedClients> {
            every { invoke(stubBusinessId) } returns MutableStateFlow(emptyList<Client>())
        }
        val names = FakeAnalyticsClientNameDataSource()
        val clock = object : Clock {
            override fun now(): Instant {
                return this@GetAnalyticsLostClientsImplTest.now
            }
        }
        val sut = GetAnalyticsLostClientsImpl(
            getAnalyticsVisits,
            getAppointmentSettings,
            AnalyticsClientNames(observeCachedClients, names),
            clock,
        )

        fun storeVisits(vararg visits: AnalyticsVisit) {
            this.visits.value = AnalyticsVisits(visits.toList(), emptySet(), isSynced = true)
        }

        suspend fun lostClients(
            query: AnalyticsClientsQuery = businessQuery,
        ): List<AnalyticsLostClient> {
            return sut.flow(query).first()
        }
    }

    private fun september(day: Int): LocalDate {
        return LocalDate(2026, 9, day)
    }

    private fun lostClientIds(count: Int): List<Uuid> {
        return (1..count).map { stubClientId(it) }
    }

    @Test
    fun `lists the clients lost in the period with their names`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storeVisits(stubVisit(anna, september(1)), stubVisit(boris, september(5)))
        fixture.names.store(mapOf(anna to AnalyticsClientName.Named("Anna", "Koval")))

        whenn()
        val result = fixture.lostClients()

        then()
        assertEquals(
            listOf(
                AnalyticsLostClient(boris, name = null, lastVisit = september(5), visits = 1),
                AnalyticsLostClient(anna, "Anna Koval", lastVisit = september(1), visits = 1),
            ),
            result,
        )
    }

    @Test
    fun `leaves removed clients out of the list`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storeVisits(stubVisit(anna, september(1)), stubVisit(boris, september(5)))
        fixture.names.store(mapOf(boris to AnalyticsClientName.Removed))

        whenn()
        val result = fixture.lostClients()

        then()
        assertEquals(listOf(anna), result.map { it.clientId })
    }

    @Test
    fun `lists only the clients lost from the employee's own visits`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storeVisits(
            stubVisit(anna, september(1)),
            stubVisit(boris, september(5), employeeId = otherEmployeeId),
        )

        whenn()
        val employeeQuery = businessQuery.copy(scope = AnalyticsScope.Employee(stubEmployeeId))
        val result = fixture.lostClients(employeeQuery)

        then()
        assertEquals(listOf(anna), result.map { it.clientId })
    }

    @Test
    fun `asks for the names of every lost client without one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storeVisits(*lostClientIds(150).map { stubVisit(it, september(1)) }.toTypedArray())

        whenn()
        fixture.sut.refresh(businessQuery)

        then()
        assertEquals(listOf(100, 50), fixture.names.fetches.map { it.size })
    }

    @Test
    fun `asks for no lost client with a known name`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storeVisits(stubVisit(anna, september(1)), stubVisit(boris, september(5)))
        fixture.names.store(mapOf(anna to AnalyticsClientName.Named("Anna", "Koval")))

        whenn()
        fixture.sut.refresh(businessQuery)

        then()
        assertEquals(listOf(listOf(boris)), fixture.names.fetches)
    }

    @Test
    fun `lists the names the refresh found and leaves out the removed clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storeVisits(stubVisit(anna, september(1)), stubVisit(boris, september(5)))
        fixture.names.remoteNames = mapOf(anna to AnalyticsClientName.Named("Anna", "Koval"))

        whenn()
        fixture.sut.refresh(businessQuery)

        then()
        assertEquals(
            listOf(AnalyticsLostClient(anna, "Anna Koval", lastVisit = september(1), visits = 1)),
            fixture.lostClients(),
        )
    }
}
