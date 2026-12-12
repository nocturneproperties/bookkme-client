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
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import library.money.api.Money
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBookedAhead
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFromNow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequestTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequests
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsService
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceFigure
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceTotal
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.services.domain.api.service.GetBusinessServices
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class GetAnalyticsReportImplTest {

    private val now = Instant.parse("2026-12-10T12:00:00Z")
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val everyDay = november.start..december.end
    private val finalFetch = Instant.parse("2027-01-20T12:00:00Z")

    private inner class Fixture {
        val days = MutableStateFlow(AnalyticsDays(emptyList(), syncedDays(everyDay, now)))
        val settings = MutableStateFlow<AppointmentSettings?>(
            AppointmentSettings.stub(
                stubBusinessId,
            ).copy(schedule = workingSchedule("08:00", "20:00")),
        )
        val employees = MutableStateFlow<List<Employee>>(emptyList())
        val services = MutableStateFlow<List<Service>>(emptyList())
        val businesses = MutableStateFlow(listOf(stubBusiness()))
        val getAnalyticsDays = mock<GetAnalyticsDays> {
            every { flow(stubBusinessId, november.start, december.end) } returns days
        }
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(stubBusinessId) } returns settings
        }
        val getEmployees = mock<GetEmployees> {
            every { flow() } returns employees
        }
        val getBusinessServices = mock<GetBusinessServices> {
            every { flow(stubBusinessId) } returns services
        }
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges> {
            every { invoke() } returns businesses
        }
        val clock = object : Clock {
            override fun now(): Instant {
                return this@GetAnalyticsReportImplTest.now
            }
        }
        val sut = GetAnalyticsReportImpl(
            getAnalyticsDays,
            getAppointmentSettings,
            getEmployees,
            getBusinessServices,
            observeUserBusinessesChanges,
            clock,
        )

        fun rows(vararg rows: AnalyticsDay) {
            days.value = days.value.copy(days = rows.toList())
        }

        suspend fun figures(
            period: AnalyticsPeriod = december,
            scope: AnalyticsScope = AnalyticsScope.Business,
        ): AnalyticsFigures {
            return requireNotNull(sut.flow(stubBusinessId, period, scope).first().figures)
        }
    }

    private fun date(month: Int, day: Int): LocalDate {
        return LocalDate(2026, month, day)
    }

    @Test
    fun `adds up the rows of the period and of the period before`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(date(12, 1)).copy(completed = 2, noShow = 1, earned = uah(6000)),
            emptyAnalyticsDay(
                date(12, 2),
                stubSecondEmployeeId,
            ).copy(completed = 1, earned = uah(3000)),
            emptyAnalyticsDay(date(11, 30)).copy(completed = 4, earned = uah(8000)),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(3, figures.current.completed)
        assertEquals(1, figures.current.noShow)
        assertEquals(uah(9000), figures.current.earned)
        assertEquals(4, figures.previous.completed)
        assertEquals(uah(8000), figures.previous.earned)
    }

    @Test
    fun `counts only the employee's rows in employee scope`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(date(12, 1)).copy(completed = 2, earned = uah(6000)),
            emptyAnalyticsDay(
                date(12, 2),
                stubSecondEmployeeId,
            ).copy(completed = 1, earned = uah(3000)),
        )

        whenn()
        val figures = fixture.figures(scope = AnalyticsScope.Employee(stubSecondEmployeeId))

        then()
        assertEquals(1, figures.current.completed)
        assertEquals(uah(3000), figures.current.earned)
    }

    @Test
    fun `counts zeros in the business currency for a period without rows`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.businesses.value = listOf(stubBusiness(currency = "PLN"))

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(0, figures.current.appointments)
        assertEquals(Money(0, Money.SupportedCurrency.PLN), figures.current.earned)
    }

    @Test
    fun `counts in the currency of the stored rows`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.businesses.value = listOf(stubBusiness(currency = "PLN"))
        fixture.rows(emptyAnalyticsDay(date(12, 1)).copy(completed = 1, earned = uah(500)))

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(uah(500), figures.current.earned)
    }

    @Test
    fun `has no figures without rows before the business is stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.businesses.value = emptyList<Business>()

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertNull(report.figures)
    }

    @Test
    fun `is synced once every day of the period was fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.days.value =
            AnalyticsDays(emptyList(), syncedDays(november.start..date(12, 30), now))

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertEquals(false, report.isSynced)
    }

    @Test
    fun `is synced once every day of the period and the period before was fetched`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertEquals(true, report.isSynced)
    }

    @Test
    fun `is not synced while a day of the period before was never fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.days.value = AnalyticsDays(emptyList(), syncedDays(date(11, 2)..december.end, now))

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertEquals(false, report.isSynced)
    }

    @Test
    fun `can be refreshed while a day of the period may still change`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertEquals(true, report.isRefreshable)
    }

    @Test
    fun `cannot be refreshed once every day of the period and the period before is final`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.days.value = AnalyticsDays(emptyList(), syncedDays(everyDay, finalFetch))

            whenn()
            val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

            then()
            assertEquals(false, report.isRefreshable)
        }

    @Test
    fun `can be refreshed while a day of the period before was never fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.days.value =
            AnalyticsDays(emptyList(), syncedDays(date(11, 2)..december.end, finalFetch))

        whenn()
        val report = fixture.sut.flow(stubBusinessId, december, AnalyticsScope.Business).first()

        then()
        assertEquals(true, report.isRefreshable)
    }

    @Test
    fun `books ahead from now today and every later day`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(date(12, 9)).copy(scheduled = 1, scheduledValue = uah(500)),
            emptyAnalyticsDay(date(12, 10)).copy(
                scheduled = 3,
                scheduledValue = uah(3000),
                fromNow = AnalyticsFromNow(
                    bookedMinutes = 60,
                    scheduledValue = uah(1000),
                    scheduled = 1,
                ),
            ),
            emptyAnalyticsDay(date(12, 20)).copy(scheduled = 2, scheduledValue = uah(4000)),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(AnalyticsBookedAhead(uah(5000), appointments = 3), figures.bookedAhead)
    }

    @Test
    fun `books nothing ahead in a finished period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.days.value = AnalyticsDays(
            listOf(emptyAnalyticsDay(date(11, 20)).copy(scheduled = 1, scheduledValue = uah(500))),
            syncedDays(date(10, 1)..december.end, now),
        )
        every { fixture.getAnalyticsDays.flow(stubBusinessId, date(10, 1), date(11, 30)) } returns
            fixture.days

        whenn()
        val figures = fixture.figures(period = november)

        then()
        assertNull(figures.bookedAhead)
        assertNull(figures.onTrackFor)
    }

    @Test
    fun `is on track for the earned and the booked ahead`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(date(12, 1)).copy(completed = 1, earned = uah(2000)),
            emptyAnalyticsDay(date(12, 11)).copy(scheduled = 1, scheduledValue = uah(1500)),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(uah(3500), figures.onTrackFor)
    }

    @Test
    fun `measures occupancy against the schedules of the active team`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(
            stubEmployee(schedule = workingSchedule("09:00", "17:00", listOf(DayOfWeek.TUESDAY))),
            stubEmployee(
                id = stubSecondEmployeeId,
                suspendedAt = Instant.parse("2026-11-01T00:00:00Z"),
            ),
        )
        fixture.rows(emptyAnalyticsDay(date(12, 1)).copy(bookedMinutes = 480))

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(5 * 8 * 60, figures.current.workingMinutes)
        assertEquals(0.2, figures.current.occupancy)
    }

    @Test
    fun `measures an employee against their own schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(
            stubEmployee(),
            stubEmployee(
                id = stubSecondEmployeeId,
                schedule = workingSchedule("09:00", "10:00", listOf(DayOfWeek.MONDAY)),
            ),
        )
        fixture.rows(emptyAnalyticsDay(date(12, 7), stubSecondEmployeeId))

        whenn()
        val figures = fixture.figures(scope = AnalyticsScope.Employee(stubSecondEmployeeId))

        then()
        assertEquals(4 * 60, figures.current.workingMinutes)
    }

    @Test
    fun `has no occupancy without the employees' schedules`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(emptyAnalyticsDay(date(12, 1)).copy(bookedMinutes = 480))

        whenn()
        val figures = fixture.figures()

        then()
        assertNull(figures.current.occupancy)
    }

    @Test
    fun `leaves the working time after now minus the time booked after now`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(stubEmployee(schedule = workingSchedule("09:00", "17:00")))
        fixture.rows(
            emptyAnalyticsDay(date(12, 10)).copy(
                fromNow = AnalyticsFromNow(
                    bookedMinutes = 60,
                    scheduledValue = uah(0),
                    scheduled = 1,
                ),
            ),
            emptyAnalyticsDay(date(12, 31)).copy(bookedMinutes = 120),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(5 * 60 + 21 * 8 * 60 - 60 - 120, figures.freeMinutesLeft)
    }

    @Test
    fun `leaves no free time in a finished period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(stubEmployee())
        fixture.days.value = AnalyticsDays(
            listOf(emptyAnalyticsDay(date(11, 20))),
            syncedDays(date(10, 1)..december.end, now),
        )
        every { fixture.getAnalyticsDays.flow(stubBusinessId, date(10, 1), date(11, 30)) } returns
            fixture.days

        whenn()
        val figures = fixture.figures(period = november)

        then()
        assertNull(figures.freeMinutesLeft)
    }

    @Test
    fun `adds up the requests sent and expired`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(
                date(12, 1),
            ).copy(requests = AnalyticsRequestTotals(created = 3, expired = 1)),
            emptyAnalyticsDay(
                date(12, 2),
            ).copy(requests = AnalyticsRequestTotals(created = 2, expired = 0)),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(AnalyticsRequests(created = 5, expired = 1), figures.requests)
    }

    @Test
    fun `hides the expired requests while auto-approval is on`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.settings.value = fixture.settings.value?.copy(automaticApproval = true)
        fixture.rows(
            emptyAnalyticsDay(
                date(12, 1),
            ).copy(requests = AnalyticsRequestTotals(created = 3, expired = 1)),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(AnalyticsRequests(created = 3, expired = null), figures.requests)
    }

    @Test
    fun `has no request figures when a day of the period has no request data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.days.value = AnalyticsDays(
            days = listOf(emptyAnalyticsDay(date(12, 1))),
            syncedDays = syncedDays(everyDay, now).map {
                if (it.day == date(12, 5)) it.copy(hasRequestData = false) else it
            },
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertNull(figures.requests)
    }

    @Test
    fun `ranks the services by revenue with their share`() = runUnitTest {
        given()
        val fixture = Fixture()
        val haircut = Uuid.random()
        val colouring = Uuid.random()
        fixture.services.value =
            listOf(stubService(haircut, "Haircut"), stubService(colouring, "Colouring"))
        fixture.rows(
            emptyAnalyticsDay(date(12, 1)).copy(
                services = listOf(
                    AnalyticsServiceTotal(haircut, completed = 2, revenue = uah(2000)),
                    AnalyticsServiceTotal(colouring, completed = 1, revenue = uah(6000)),
                ),
            ),
            emptyAnalyticsDay(date(12, 2)).copy(
                services = listOf(
                    AnalyticsServiceTotal(haircut, completed = 2, revenue = uah(2000)),
                ),
            ),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(
            listOf(
                AnalyticsServiceFigure(colouring, "Colouring", 1, uah(6000), share = 0.6),
                AnalyticsServiceFigure(haircut, "Haircut", 4, uah(4000), share = 0.4),
            ),
            figures.services,
        )
    }

    @Test
    fun `lists the services nobody booked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val haircut = Uuid.random()
        val shave = Uuid.random()
        fixture.services.value =
            listOf(stubService(haircut, "Haircut"), stubService(shave, "Shave"))
        fixture.rows(
            emptyAnalyticsDay(date(12, 1)).copy(
                services = listOf(
                    AnalyticsServiceTotal(haircut, completed = 1, revenue = uah(1000)),
                ),
            ),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(listOf(AnalyticsService(shave, "Shave")), figures.servicesNotBooked)
    }

    @Test
    fun `lists only the employee's own services as not booked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val haircut = stubService(Uuid.random(), "Haircut")
        val shave = stubService(Uuid.random(), "Shave")
        fixture.services.value = listOf(haircut, shave)
        fixture.employees.value = listOf(stubEmployee(services = listOf(shave)))
        fixture.rows(emptyAnalyticsDay(date(12, 1)))

        whenn()
        val figures = fixture.figures(scope = AnalyticsScope.Employee(stubEmployeeId))

        then()
        assertEquals(listOf(AnalyticsService(shave.id, "Shave")), figures.servicesNotBooked)
    }

    @Test
    fun `counts the appointments that were not cancelled by weekday`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(date(12, 7)).copy(completed = 2, cancelled = 5, noShow = 1),
            emptyAnalyticsDay(date(12, 14)).copy(scheduled = 3, unresolved = 1),
            emptyAnalyticsDay(date(12, 8)).copy(completed = 1),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(7, figures.appointmentsByWeekday[DayOfWeek.MONDAY])
        assertEquals(1, figures.appointmentsByWeekday[DayOfWeek.TUESDAY])
        assertEquals(0, figures.appointmentsByWeekday[DayOfWeek.SUNDAY])
    }

    @Test
    fun `counts the completed visits by weekday and hour`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(date(12, 7)).copy(completedByHour = listOf(AnalyticsBucket(10, 2))),
            emptyAnalyticsDay(date(12, 14)).copy(
                completedByHour = listOf(AnalyticsBucket(10, 1), AnalyticsBucket(15, 1)),
            ),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(mapOf(10 to 3, 15 to 1), figures.completedByWeekdayHour[DayOfWeek.MONDAY])
    }

    @Test
    fun `merges the lead time histograms of the period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rows(
            emptyAnalyticsDay(
                date(12, 1),
            ).copy(leadTimeDays = listOf(AnalyticsBucket(0, 1), AnalyticsBucket(5, 1))),
            emptyAnalyticsDay(
                date(12, 2),
            ).copy(leadTimeDays = listOf(AnalyticsBucket(5, 2), AnalyticsBucket(61, 1))),
        )

        whenn()
        val figures = fixture.figures()

        then()
        assertEquals(
            listOf(AnalyticsBucket(0, 1), AnalyticsBucket(5, 3), AnalyticsBucket(61, 1)),
            figures.current.leadTimeDays,
        )
        assertEquals(5, figures.current.medianLeadTimeDays)
    }

    @Test
    fun `refreshes the days of the period and of the period before`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsDays.refresh(any(), any(), any(), any()) } returns Unit

        whenn()
        fixture.sut.refresh(stubBusinessId, december, force = true)

        then()
        verifySuspend {
            fixture.getAnalyticsDays.refresh(stubBusinessId, november.start, december.end, true)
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
        assertFailsWith<GetAnalyticsReport.Error.AccessDenied> { result.getOrThrow() }
    }
}
