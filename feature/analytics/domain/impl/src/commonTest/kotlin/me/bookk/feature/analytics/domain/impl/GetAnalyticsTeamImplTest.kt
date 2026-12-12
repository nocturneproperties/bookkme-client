package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import library.money.api.Money
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetAnalyticsTeamImplTest {

    private val now = Instant.parse("2026-12-10T12:00:00Z")
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val thirdEmployeeId = Uuid.parse("00000000-0000-0000-0000-0000000000e3")

    private inner class Fixture {
        val days =
            MutableStateFlow(
                AnalyticsDays(emptyList(), syncedDays(november.start..december.end, now)),
            )
        val employees = MutableStateFlow<List<Employee>>(emptyList())
        val businesses = MutableStateFlow(listOf(stubBusiness()))
        val getAnalyticsDays = mock<GetAnalyticsDays> {
            every { flow(stubBusinessId, november.start, december.end) } returns days
        }
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(stubBusinessId) } returns MutableStateFlow<AppointmentSettings?>(
                AppointmentSettings.stub(
                    stubBusinessId,
                ).copy(schedule = workingSchedule("08:00", "20:00")),
            )
        }
        val getEmployees = mock<GetEmployees> {
            every { flow() } returns employees
        }
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges> {
            every { invoke() } returns businesses
        }
        val clock = object : Clock {
            override fun now(): Instant {
                return this@GetAnalyticsTeamImplTest.now
            }
        }
        val sut = GetAnalyticsTeamImpl(
            getAnalyticsDays,
            getAppointmentSettings,
            getEmployees,
            observeUserBusinessesChanges,
            clock,
        )

        fun rows(vararg rows: AnalyticsDay) {
            days.value = days.value.copy(days = rows.toList())
        }

        suspend fun team(): AnalyticsTeam {
            return requireNotNull(sut.flow(stubBusinessId, december).first().team)
        }
    }

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    private fun Fixture.threeEmployees() {
        employees.value = listOf(
            stubEmployee(
                id = stubEmployeeId,
                name = "Olena",
                createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            ),
            stubEmployee(
                id = stubSecondEmployeeId,
                name = "Andrii",
                createdAt = Instant.parse("2026-02-01T00:00:00Z"),
            ),
            stubEmployee(
                id = thirdEmployeeId,
                name = "Iryna",
                createdAt = Instant.parse("2026-03-01T00:00:00Z"),
            ),
        )
    }

    @Test
    fun `orders the members by revenue`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.rows(
            emptyAnalyticsDay(date(12, 1), stubEmployeeId).copy(earned = uah(1000)),
            emptyAnalyticsDay(date(12, 1), stubSecondEmployeeId).copy(earned = uah(3000)),
            emptyAnalyticsDay(date(12, 1), thirdEmployeeId).copy(earned = uah(2000)),
        )

        whenn()
        val team = fixture.team()

        then()
        assertEquals(listOf("Andrii", "Iryna", "Olena"), team.members.map { it.employee.name })
    }

    @Test
    fun `gives each member a share of the revenue`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.rows(
            emptyAnalyticsDay(date(12, 1), stubEmployeeId).copy(earned = uah(1000)),
            emptyAnalyticsDay(date(12, 1), stubSecondEmployeeId).copy(earned = uah(3000)),
        )

        whenn()
        val team = fixture.team()

        then()
        assertEquals(listOf(0.75, 0.25, 0.0), team.members.map { it.revenueShare })
        assertEquals(uah(4000), team.total.earned)
    }

    @Test
    fun `keeps each member's position from when they joined`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.rows(emptyAnalyticsDay(date(12, 1), thirdEmployeeId).copy(earned = uah(1000)))

        whenn()
        val team = fixture.team()

        then()
        assertEquals(
            mapOf("Iryna" to 2, "Olena" to 0, "Andrii" to 1),
            team.members.associate { it.employee.name to it.employee.position },
        )
    }

    @Test
    fun `lists a suspended employee only with revenue in the period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val suspendedAt = Instant.parse("2026-12-05T00:00:00Z")
        fixture.employees.value = listOf(
            stubEmployee(id = stubEmployeeId, name = "Olena"),
            stubEmployee(id = stubSecondEmployeeId, name = "Andrii", suspendedAt = suspendedAt),
            stubEmployee(id = thirdEmployeeId, name = "Iryna", suspendedAt = suspendedAt),
        )
        fixture.rows(emptyAnalyticsDay(date(12, 1), stubSecondEmployeeId).copy(earned = uah(1000)))

        whenn()
        val team = fixture.team()

        then()
        assertEquals(listOf("Andrii", "Olena"), team.members.map { it.employee.name })
    }

    @Test
    fun `measures each member against their own schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(
            stubEmployee(id = stubEmployeeId, schedule = workingSchedule("09:00", "17:00")),
            stubEmployee(id = stubSecondEmployeeId, schedule = workingSchedule("09:00", "13:00")),
        )
        fixture.rows(emptyAnalyticsDay(date(12, 1)))

        whenn()
        val team = fixture.team()

        then()
        assertEquals(
            mapOf(stubEmployeeId to 31 * 8 * 60, stubSecondEmployeeId to 31 * 4 * 60),
            team.members.associate { it.employee.id to it.current.workingMinutes },
        )
        assertEquals(31 * 12 * 60, team.total.workingMinutes)
    }

    @Test
    fun `averages the completed visits over the members`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.rows(
            emptyAnalyticsDay(date(12, 1), stubEmployeeId).copy(completed = 4),
            emptyAnalyticsDay(date(12, 1), stubSecondEmployeeId).copy(completed = 2),
        )

        whenn()
        val team = fixture.team()

        then()
        assertEquals(2.0, team.averageCompleted)
    }

    @Test
    fun `adds up the period before for every member`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.rows(emptyAnalyticsDay(date(11, 3), stubEmployeeId).copy(completed = 5))

        whenn()
        val team = fixture.team()

        then()
        assertEquals(5, team.members.single { it.employee.id == stubEmployeeId }.previous.completed)
        assertEquals(5, team.previousTotal.completed)
    }

    @Test
    fun `lists every member with zeros for a period without rows`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.businesses.value = listOf(stubBusiness(currency = "PLN"))

        whenn()
        val team = fixture.team()

        then()
        assertEquals(3, team.members.size)
        assertEquals(Money(0, Money.SupportedCurrency.PLN), team.total.earned)
        assertEquals(listOf(0, 0, 0), team.members.map { it.current.appointments })
    }

    @Test
    fun `has no team without rows before the business is stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.threeEmployees()
        fixture.businesses.value = emptyList<Business>()

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december).first()

        then()
        assertNull(report.team)
    }

    @Test
    fun `is not synced while a day of the period before was never fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.days.value = AnalyticsDays(
            emptyList(),
            syncedDays(LocalDate(2026, 11, 2)..december.end, now),
        )

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december).first()

        then()
        assertEquals(false, report.isSynced)
    }

    @Test
    fun `refreshes the days of the period and of the period before`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsDays.refresh(any(), any(), any(), any()) } returns Unit

        whenn()
        fixture.sut.refresh(stubBusinessId, december, force = false)

        then()
        verifySuspend {
            fixture.getAnalyticsDays.refresh(stubBusinessId, november.start, december.end, false)
        }
    }

    @Test
    fun `fails with access denied when the days are denied`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsDays.refresh(any(), any(), any(), any())
        } throws GetAnalyticsDays.Error.AccessDenied()

        whenn()
        val result = runCatching { fixture.sut.refresh(stubBusinessId, december, force = false) }

        then()
        assertFailsWith<GetAnalyticsTeam.Error.AccessDenied> { result.getOrThrow() }
    }
}
