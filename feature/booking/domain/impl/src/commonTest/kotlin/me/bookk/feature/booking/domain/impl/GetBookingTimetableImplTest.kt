package me.bookk.feature.booking.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.GetBookingInfo
import me.bookk.feature.appointments.domain.api.entity.BookingInfo
import me.bookk.feature.booking.domain.api.GetBookingTimetable
import me.bookk.feature.booking.domain.api.entity.BookingSpecialist
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.GetBookableEmployees
import me.bookk.feature.employees.domain.api.entity.BookableEmployee
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

class GetBookingTimetableImplTest {

    private val businessId = Uuid.random()
    private val kyiv = TimeZone.of("Europe/Kyiv")
    private val schedule = WorkingSchedule(
        days = DayOfWeek.entries.associateWith {
            DayOfWeekSchedule.default(it).copy(isActive = it != DayOfWeek.SUNDAY)
        },
        dayOffs = listOf(DayOffRange(LocalDate(2026, 11, 25), LocalDate(2026, 11, 26))),
    )
    private val studio = stubBusiness(businessId, "Studio Lumen", kyiv, schedule)
    private val andrii = stubEmployee(businessId, "Andrii", "Koval", emptyList())
    private val maria = stubEmployee(businessId, "Maria", "Shevchuk", emptyList())

    private inner class Fixture {
        val dataSource = FakeBookingPreparationDataSource()
        val savedBusinesses = MutableStateFlow(listOf(studio))
        val savedEmployees = MutableStateFlow(listOf(andrii, maria))
        val getBusinesses = mock<GetBusinesses> {
            every { flow(setOf(businessId)) } returns savedBusinesses
            everySuspend { refresh(setOf(businessId)) } returns listOf(studio)
        }
        val getBookableEmployees = mock<GetBookableEmployees> {
            every { flow(businessId) } returns savedEmployees
            everySuspend { refresh(businessId) } returns listOf(andrii, maria)
        }
        val bookingInfo = MutableStateFlow<BookingInfo?>(null)
        val getBookingInfo = mock<GetBookingInfo> {
            every { flow(businessId) } returns bookingInfo
        }
        val sut = GetBookingTimetableImpl(
            dataSource,
            getBusinesses,
            getBookableEmployees,
            getBookingInfo,
        )

        fun saveBusinesses(vararg businesses: Business) {
            savedBusinesses.value = businesses.toList()
        }
    }

    private fun BookableEmployee.toExpectedSpecialist(): BookingSpecialist {
        return BookingSpecialist(id = id, name = name, lastName = lastName)
    }

    @Test
    fun `names the business, its time zone and the picked specialist`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = maria.id)

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(
            BookingTimetable(
                businessName = "Studio Lumen",
                timeZone = kyiv,
                specialist = maria.toExpectedSpecialist(),
                closedWeekdays = setOf(DayOfWeek.SUNDAY),
                daysOff = listOf(LocalDate(2026, 11, 25)..LocalDate(2026, 11, 26)),
            ),
            timetable,
        )
    }

    @Test
    fun `tells a demo business from a real one`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val real = fixture.sut.flow(businessId).first()
        fixture.saveBusinesses(studio.copy(isDemo = true))
        val demo = fixture.sut.flow(businessId).first()

        then()
        assertEquals(false, real.isDemo)
        assertEquals(true, demo.isDemo)
    }

    @Test
    fun `limits booking to the days ahead the business takes bookings`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = maria.id)
        fixture.bookingInfo.value = BookingInfo(
            businessId = businessId,
            appointmentNote = "",
            onlineBookingPaused = false,
            maxBookingDaysAhead = 60,
            minBookingNoticeMinutes = 0,
        )

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(60, timetable.maxBookingDaysAhead)
    }

    @Test
    fun `limits booking to two years while the booking info is not cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = maria.id)

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(730, timetable.maxBookingDaysAhead)
    }

    @Test
    fun `tells how long before the start the business takes bookings`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.bookingInfo.value = BookingInfo(
            businessId = businessId,
            appointmentNote = "",
            onlineBookingPaused = false,
            maxBookingDaysAhead = 60,
            minBookingNoticeMinutes = 120,
        )

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(120, timetable.minBookingNoticeMinutes)
    }

    @Test
    fun `has no notice while the booking info is not cached`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(0, timetable.minBookingNoticeMinutes)
    }

    @Test
    fun `tells the business is closed on its days off and inactive weekdays`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = maria.id)

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        val week = (23..29).map { LocalDate(2026, 11, it) }
        assertEquals(
            listOf(false, false, true, true, false, false, true),
            week.map { timetable.isClosedOn(it) },
        )
    }

    @Test
    fun `opens an extra working day on a closed weekday`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sunday = LocalDate(2026, 11, 29)
        fixture.saveBusinesses(studio.copy(schedule = schedule.withExtraWorkDay(sunday)))

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(false, timetable.isClosedOn(sunday))
        assertEquals(true, timetable.isClosedOn(LocalDate(2026, 12, 6)))
    }

    @Test
    fun `opens an extra working day inside a day off`() = runUnitTest {
        given()
        val fixture = Fixture()
        val dayOff = LocalDate(2026, 11, 25)
        fixture.saveBusinesses(studio.copy(schedule = schedule.withExtraWorkDay(dayOff)))

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(false, timetable.isClosedOn(dayOff))
        assertEquals(true, timetable.isClosedOn(LocalDate(2026, 11, 26)))
    }

    private fun WorkingSchedule.withExtraWorkDay(date: LocalDate): WorkingSchedule {
        return copy(
            extraWorkDays = listOf(
                ExtraWorkDay(date, listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0)))),
            ),
        )
    }

    @Test
    fun `refreshes the business and its bookable specialists`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(businessId)

        then()
        verifySuspend {
            fixture.getBusinesses.refresh(setOf(businessId))
            fixture.getBookableEmployees.refresh(businessId)
        }
    }

    @Test
    fun `throws business not found when the business is not returned`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getBusinesses.refresh(setOf(businessId)) } returns emptyList()

        whenn()
        val call = suspend { fixture.sut.refresh(businessId) }

        then()
        assertFailsWith<GetBookingTimetable.Error.BusinessNotFound> { call() }
    }

    @Test
    fun `has no specialist when the picked one is no longer bookable`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = Uuid.random())

        whenn()
        val timetable = fixture.sut.flow(businessId).first()

        then()
        assertEquals(null, timetable.specialist)
    }

    @Test
    fun `waits for the business to be saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = andrii.id)
        fixture.saveBusinesses()

        val timetables = mutableListOf<BookingTimetable>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut.flow(businessId).toList(timetables)
        }

        whenn()
        fixture.saveBusinesses(studio)

        then()
        assertEquals(listOf("Studio Lumen"), timetables.map { it.businessName })
    }

    @Test
    fun `follows the specialist picked later`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dataSource.select(businessId, specialistId = andrii.id)

        whenn()
        fixture.dataSource.select(businessId, specialistId = maria.id)

        then()
        assertEquals(
            maria.toExpectedSpecialist(),
            fixture.sut.flow(businessId).first().specialist,
        )
    }
}
