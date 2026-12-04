package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.SetWorkHours
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import me.bookk.feature.business.domain.impl.stubBusinessPermissions
import me.bookk.feature.business.domain.impl.stubDayOff
import me.bookk.feature.business.domain.impl.stubDaySchedule
import me.bookk.feature.business.domain.impl.stubWorkingSchedule
import me.bookk.feature.employees.domain.api.GetEmployee
import me.bookk.feature.employees.domain.api.UpdateEmployee
import me.bookk.feature.employees.domain.api.entity.Employee
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class SetWorkHoursImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class UpdateFailure : Exception()

    private class Fixture {
        val businessDataSource = mock<BusinessDataSource>()
        val updateBusiness = mock<UpdateBusiness>()
        val getEmployee = mock<GetEmployee>()
        val updateEmployee = mock<UpdateEmployee>()
        val sut = SetWorkHoursImpl(businessDataSource, updateBusiness, getEmployee, updateEmployee)
    }

    private val employeeId = Uuid.random()

    private val employeeUserId = Uuid.random()

    private val businessDayOff = stubDayOff()

    private val vacation =
        stubDayOff(start = LocalDate(2026, 12, 20), end = LocalDate(2026, 12, 31))

    private val saturdayOnly: Map<DayOfWeek, DayOfWeekSchedule> = DayOfWeek.entries.associateWith {
        stubDaySchedule(
            dayOfWeek = it,
            workingTime = listOf(WorkHour(LocalTime(10, 0), LocalTime(14, 0))),
            isActive = it == DayOfWeek.SATURDAY,
        )
    }

    private fun businessWith(
        employeeId: Uuid? = this.employeeId,
        canEditEmployees: Boolean = true,
    ): Business {
        return stubBusiness(
            schedule = stubWorkingSchedule(dayOffs = listOf(businessDayOff)),
            permissions = stubBusinessPermissions().copy(
                employees = ResourcePermission(view = true, update = canEditEmployees),
            ),
        ).copy(
            employeeId = employeeId,
            description = "About",
            address = "Main street 1",
            clientDataRetentionMonths = 60,
        )
    }

    private fun employee(businessId: Uuid): Employee {
        return Employee(
            id = employeeId,
            businessId = businessId,
            name = "Anna",
            lastName = "Nowak",
            phone = null,
            email = null,
            userId = employeeUserId,
            services = emptyList(),
            schedule = stubWorkingSchedule(dayOffs = listOf(vacation)),
            createdAt = Instant.fromEpochMilliseconds(0),
            permissions = stubBusinessPermissions(),
            suspendedAt = null,
            label = "Stylist",
        )
    }

    private fun Fixture.stub(business: Business) {
        everySuspend { businessDataSource.getBusinessById(business.id) } returns business
        everySuspend { updateBusiness(any()) } calls { (update: Business.Update) ->
            business.copy(schedule = update.schedule, isScheduleSet = true)
        }
        val employee = employee(business.id)
        everySuspend { getEmployee.refresh(business.id, employeeId) } returns Unit
        every { getEmployee.flow(employeeId) } returns flowOf(employee)
        everySuspend { updateEmployee(any()) } calls { (updated: Employee) -> updated }
    }

    @Test
    fun `saves the new working days and keeps the rest of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend {
            fixture.updateBusiness(
                Business.Update(
                    id = business.id,
                    name = business.name,
                    description = business.description,
                    address = business.address,
                    location = business.location,
                    currency = business.currency,
                    socials = business.socials,
                    schedule = business.schedule.copy(days = saturdayOnly),
                    clientDataRetentionMonths = business.clientDataRetentionMonths,
                ),
            )
        }
    }

    @Test
    fun `sets the working days of the user's own employee to the business hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)
        val employee = employee(business.id)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend {
            fixture.updateEmployee(
                employee.copy(schedule = employee.schedule.copy(days = saturdayOnly)),
            )
        }
    }

    @Test
    fun `keeps the employee's own days off`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)
        var updated: Employee? = null
        everySuspend { fixture.updateEmployee(any()) } calls { (it: Employee) ->
            it.also { updated = it }
        }

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        assertEquals(listOf(vacation), updated?.schedule?.dayOffs)
    }

    @Test
    fun `refreshes the employee before overwriting the schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend(VerifyMode.order) {
            fixture.getEmployee.refresh(business.id, employeeId)
            fixture.updateEmployee(any())
        }
    }

    @Test
    fun `leaves employees alone when the user is not an employee of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(employeeId = null)
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend(VerifyMode.not) { fixture.updateEmployee(any()) }
    }

    @Test
    fun `leaves employees alone when the user may not edit employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(canEditEmployees = false)
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend(VerifyMode.not) { fixture.updateEmployee(any()) }
    }

    @Test
    fun `throws ActiveDayWithoutWorkHours when an active day has no hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.ActiveDayWithoutWorkHours()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<SetWorkHours.Error.ActiveDayWithoutWorkHours> { result.getOrThrow() }
    }

    @Test
    fun `throws EmptyWorkHourRange when a range starts and ends at the same time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.EmptyWorkHourRange()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<SetWorkHours.Error.EmptyWorkHourRange> { result.getOrThrow() }
    }

    @Test
    fun `does not touch the own schedule when the business hours are not saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)
        everySuspend { fixture.updateBusiness(any()) } throws UpdateFailure()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<UpdateFailure> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.updateEmployee(any()) }
    }

    @Test
    fun `rethrows when the employee update fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business)
        everySuspend { fixture.updateEmployee(any()) } throws UpdateFailure()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<UpdateFailure> { result.getOrThrow() }
    }
}
