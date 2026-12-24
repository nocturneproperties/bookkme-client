package me.bookk.feature.employees.domain.impl

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.IsBusinessOwner
import me.bookk.feature.employees.domain.api.UpdateEmployee
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.domain.datasource.EmployeeDataSource
import me.bookk.feature.employees.domain.datasource.EmployeeErrorCodes
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.uuid.Uuid
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateEmployeeImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val dataSource = mock<EmployeeDataSource>()
        val isBusinessOwner = mock<IsBusinessOwner> {
            everySuspend { invoke(any(), any()) } returns false
            everySuspend { invoke(any()) } returns true
        }
        val getBusinesses = mock<GetBusinesses> {
            every { flow(any()) } returns flowOf(emptyList())
        }
        val sut = UpdateEmployeeImpl(dataSource, isBusinessOwner, getBusinesses)

        fun stubBusinessSchedule(employee: Employee, schedule: WorkingSchedule) {
            every { getBusinesses.flow(setOf(employee.businessId)) } returns
                flowOf(listOf(stubBusiness(id = employee.businessId, schedule = schedule)))
        }

        fun stubSaved() {
            everySuspend { dataSource.updateEmployee(any()) } calls { (sent: Employee) -> sent }
            everySuspend { dataSource.updateEmployeePermissions(any(), any(), any()) } calls
                { (_: Uuid, _: Uuid, _: BusinessPermissions) -> stubEmployee() }
            everySuspend { dataSource.saveEmployeesInDb(any()) } returns Unit
        }

        fun stubSuccess(
            employee: Employee,
            profile: Employee = employee,
            permissions: Employee = employee,
        ) {
            everySuspend { dataSource.updateEmployee(employee) } returns profile
            everySuspend {
                dataSource.updateEmployeePermissions(
                    employee.businessId,
                    employee.id,
                    employee.permissions,
                )
            } returns permissions
            everySuspend { dataSource.saveEmployeesInDb(any()) } returns Unit
        }
    }

    private fun Employee.withEmployeesAccess() = copy(
        permissions = permissions.copy(
            employees = ResourcePermission(view = true, update = true, delete = false),
        ),
    )

    @Test
    fun `sends the edited permissions in the permissions request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee().withEmployeesAccess()
        fixture.stubSuccess(employee)

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.dataSource.updateEmployeePermissions(
                employee.businessId,
                employee.id,
                employee.permissions,
            )
        }
    }

    @Test
    fun `does not send the permissions request for the business owner`() = runUnitTest {
        given()
        val fixture = Fixture()
        val owner = stubEmployee()
        everySuspend { fixture.isBusinessOwner(owner.userId, owner.businessId) } returns true
        everySuspend { fixture.dataSource.updateEmployee(owner) } returns owner
        everySuspend { fixture.dataSource.saveEmployeesInDb(any()) } returns Unit

        whenn()
        fixture.sut(owner)

        then()
        verifySuspend(VerifyMode.not) {
            fixture.dataSource.updateEmployeePermissions(any(), any(), any())
        }
    }

    @Test
    fun `does not send the permissions request when the current user is not the business owner`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val employee = stubEmployee().withEmployeesAccess()
            everySuspend { fixture.isBusinessOwner(employee.businessId) } returns false
            everySuspend { fixture.dataSource.updateEmployee(employee) } returns employee
            everySuspend { fixture.dataSource.saveEmployeesInDb(any()) } returns Unit

            whenn()
            fixture.sut(employee)

            then()
            verifySuspend(VerifyMode.not) {
                fixture.dataSource.updateEmployeePermissions(any(), any(), any())
            }
        }

    @Test
    fun `saves and returns the profile response for the business owner`() = runUnitTest {
        given()
        val fixture = Fixture()
        val owner = stubEmployee()
        val profileResponse = owner.copy(name = "Updated")
        everySuspend { fixture.isBusinessOwner(owner.userId, owner.businessId) } returns true
        everySuspend { fixture.dataSource.updateEmployee(owner) } returns profileResponse
        everySuspend { fixture.dataSource.saveEmployeesInDb(any()) } returns Unit

        whenn()
        val result = fixture.sut(owner)

        then()
        assertEquals(profileResponse, result)
        verifySuspend { fixture.dataSource.saveEmployeesInDb(listOf(profileResponse)) }
    }

    @Test
    fun `returns profile from the update response and permissions from the permissions response`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val employee = stubEmployee()
            val profileResponse = employee.copy(name = "Updated")
            val permissionsResponse = employee.withEmployeesAccess()
            fixture.stubSuccess(
                employee,
                profile = profileResponse,
                permissions = permissionsResponse,
            )

            whenn()
            val result = fixture.sut(employee)

            then()
            assertEquals(
                profileResponse.copy(permissions = permissionsResponse.permissions),
                result,
            )
        }

    @Test
    fun `sends both requests concurrently`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        val permissionsRequestStarted = CompletableDeferred<Unit>()
        everySuspend { fixture.dataSource.updateEmployee(employee) } calls
            {
                permissionsRequestStarted.await()
                employee
            }
        everySuspend {
            fixture.dataSource.updateEmployeePermissions(
                employee.businessId,
                employee.id,
                employee.permissions,
            )
        } calls
            {
                permissionsRequestStarted.complete(Unit)
                employee
            }
        everySuspend { fixture.dataSource.saveEmployeesInDb(any()) } returns Unit

        whenn()
        val result = withTimeout(1_000) { fixture.sut(employee) }

        then()
        assertEquals(employee, result)
    }

    @Test
    fun `saves the merged employee in the database`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        val profileResponse = employee.copy(lastName = "Updated")
        val permissionsResponse = employee.withEmployeesAccess()
        fixture.stubSuccess(employee, profile = profileResponse, permissions = permissionsResponse)

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend {
            fixture.dataSource.saveEmployeesInDb(
                listOf(profileResponse.copy(permissions = permissionsResponse.permissions)),
            )
        }
    }

    @Test
    fun `does not touch the database when a request fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        everySuspend { fixture.dataSource.updateEmployee(employee) } returns employee
        everySuspend {
            fixture.dataSource.updateEmployeePermissions(
                employee.businessId,
                employee.id,
                employee.permissions,
            )
        } throws IllegalStateException("network")
        everySuspend { fixture.dataSource.saveEmployeesInDb(any()) } returns Unit

        whenn()
        runCatching { fixture.sut(employee) }

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveEmployeesInDb(any()) }
    }

    @Test
    fun `throws ValidationError on BUSINESS_EMPLOYEE_VALIDATION_ERROR`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(EmployeeErrorCodes.BUSINESS_EMPLOYEE_VALIDATION_ERROR, "msg")

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.ValidationError> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `throws ActiveDayWithoutWorkHours on BUSINESS_EMPLOYEE_ACTIVE_DAY_WITHOUT_WORK_HOURS`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val employee = stubEmployee()
            fixture.stubSuccess(employee)
            everySuspend { fixture.dataSource.updateEmployee(employee) } throws
                DomainError.BusinessError(
                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_ACTIVE_DAY_WITHOUT_WORK_HOURS,
                    "msg",
                )

            whenn()
            then()
            assertFailsWith<UpdateEmployee.Error.ActiveDayWithoutWorkHours> {
                fixture.sut(employee)
            }
        }

    @Test
    fun `throws EmptyWorkHourRange on BUSINESS_EMPLOYEE_EMPTY_WORK_HOUR_RANGE`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_EMPLOYEE_EMPTY_WORK_HOUR_RANGE,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.EmptyWorkHourRange> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `throws InvalidDayOffRange on BUSINESS_EMPLOYEE_INVALID_DAY_OFF_RANGE`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_EMPLOYEE_INVALID_DAY_OFF_RANGE,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.InvalidDayOffRange> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `throws ScheduleFollowsBusiness on BUSINESS_EMPLOYEE_SCHEDULE_FOLLOWS_BUSINESS`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK)
            fixture.stubSuccess(employee)
            everySuspend { fixture.dataSource.updateEmployee(employee) } throws
                DomainError.BusinessError(
                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_SCHEDULE_FOLLOWS_BUSINESS,
                    "msg",
                )

            whenn()
            then()
            assertFailsWith<UpdateEmployee.Error.ScheduleFollowsBusiness> {
                fixture.sut(employee)
            }
        }

    @Test
    fun `sends the schedule following mode with the profile update`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(scheduleFollowing = ScheduleFollowing.FULL)
        fixture.stubSaved()

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend {
            fixture.dataSource.updateEmployee(
                matches { it.scheduleFollowing == ScheduleFollowing.FULL },
            )
        }
    }

    @Test
    fun `sends the business weekly hours with the own days off when following the working week`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val employee = stubEmployee(
                scheduleFollowing = ScheduleFollowing.WORKING_WEEK,
                schedule = OWN_SCHEDULE,
            )
            fixture.stubBusinessSchedule(employee, BUSINESS_SCHEDULE)
            fixture.stubSaved()

            whenn()
            fixture.sut(employee)

            then()
            verifySuspend {
                fixture.dataSource.updateEmployee(
                    matches {
                        it.schedule == OWN_SCHEDULE.copy(days = BUSINESS_SCHEDULE.days)
                    },
                )
            }
        }

    @Test
    fun `sends the business schedule when following the whole schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(
            scheduleFollowing = ScheduleFollowing.FULL,
            schedule = OWN_SCHEDULE,
        )
        fixture.stubBusinessSchedule(employee, BUSINESS_SCHEDULE)
        fixture.stubSaved()

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend {
            fixture.dataSource.updateEmployee(matches { it.schedule == BUSINESS_SCHEDULE })
        }
    }

    @Test
    fun `sends the own schedule when the employee does not follow the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(
            scheduleFollowing = ScheduleFollowing.OWN,
            schedule = OWN_SCHEDULE,
        )
        fixture.stubBusinessSchedule(employee, BUSINESS_SCHEDULE)
        fixture.stubSaved()

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend {
            fixture.dataSource.updateEmployee(matches { it.schedule == OWN_SCHEDULE })
        }
    }

    @Test
    fun `sends the schedule unchanged when the followed business is not stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(
            scheduleFollowing = ScheduleFollowing.FULL,
            schedule = OWN_SCHEDULE,
        )
        fixture.stubSaved()

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend {
            fixture.dataSource.updateEmployee(matches { it.schedule == OWN_SCHEDULE })
        }
    }

    @Test
    fun `saves the employee from the response instead of what was sent`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(scheduleFollowing = ScheduleFollowing.FULL)
        val stored = employee.copy(schedule = BUSINESS_SCHEDULE)
        everySuspend { fixture.dataSource.updateEmployee(any()) } returns stored
        everySuspend {
            fixture.dataSource.updateEmployeePermissions(any(), any(), any())
        } returns stored
        everySuspend { fixture.dataSource.saveEmployeesInDb(any()) } returns Unit

        whenn()
        val result = fixture.sut(employee)

        then()
        assertEquals(BUSINESS_SCHEDULE, result.schedule)
        verifySuspend { fixture.dataSource.saveEmployeesInDb(listOf(stored)) }
    }

    @Test
    fun `throws ExtraWorkDayWithoutWorkHours on its backend error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_EMPLOYEE_EXTRA_WORK_DAY_WITHOUT_WORK_HOURS,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.ExtraWorkDayWithoutWorkHours> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `throws ExtraWorkDayInPast on its backend error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_EMPLOYEE_EXTRA_WORK_DAY_IN_PAST,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.ExtraWorkDayInPast> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `throws DuplicateExtraWorkDay on its backend error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_EMPLOYEE_DUPLICATE_EXTRA_WORK_DAY,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.DuplicateExtraWorkDay> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `throws ExtraWorkDaysLimitReached on its backend error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend { fixture.dataSource.updateEmployee(employee) } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_EMPLOYEE_EXTRA_WORK_DAYS_LIMIT_REACHED,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.ExtraWorkDaysLimitReached> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `sends the own extra work days with the business weekly hours for a working week follower`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val ownSchedule = OWN_SCHEDULE.copy(extraWorkDays = listOf(EXTRA_SUNDAY))
            val employee = stubEmployee(
                scheduleFollowing = ScheduleFollowing.WORKING_WEEK,
                schedule = ownSchedule,
            )
            fixture.stubBusinessSchedule(employee, BUSINESS_SCHEDULE)
            fixture.stubSaved()

            whenn()
            fixture.sut(employee)

            then()
            verifySuspend {
                fixture.dataSource.updateEmployee(
                    matches {
                        it.schedule.extraWorkDays == listOf(EXTRA_SUNDAY) &&
                            it.schedule.dayOffs == OWN_SCHEDULE.dayOffs &&
                            it.schedule.days == BUSINESS_SCHEDULE.days
                    },
                )
            }
        }

    @Test
    fun `stores the extra work days of the saved employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(
            schedule = OWN_SCHEDULE.copy(extraWorkDays = listOf(EXTRA_SUNDAY)),
        )
        fixture.stubSaved()

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend {
            fixture.dataSource.saveEmployeesInDb(
                matches { it.single().schedule.extraWorkDays == listOf(EXTRA_SUNDAY) },
            )
        }
    }

    @Test
    fun `throws InsufficientGrant on BUSINESS_INSUFFICIENT_GRANT_PERMISSION`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee()
        fixture.stubSuccess(employee)
        everySuspend {
            fixture.dataSource.updateEmployeePermissions(
                employee.businessId,
                employee.id,
                employee.permissions,
            )
        } throws
            DomainError.BusinessError(
                EmployeeErrorCodes.BUSINESS_INSUFFICIENT_GRANT_PERMISSION,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateEmployee.Error.InsufficientGrant> {
            fixture.sut(employee)
        }
    }

    @Test
    fun `sends the label with the profile update`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(label = "Senior stylist")
        fixture.stubSuccess(employee)

        whenn()
        fixture.sut(employee)

        then()
        verifySuspend { fixture.dataSource.updateEmployee(employee) }
    }

    @Test
    fun `sends the label without surrounding spaces`() = runUnitTest {
        given()
        val fixture = Fixture()
        val trimmed = stubEmployee(label = "Senior stylist")
        fixture.stubSuccess(trimmed)

        whenn()
        fixture.sut(trimmed.copy(label = "  Senior stylist  "))

        then()
        verifySuspend { fixture.dataSource.updateEmployee(trimmed) }
    }

    @Test
    fun `clears a blank label`() = runUnitTest {
        given()
        val fixture = Fixture()
        val cleared = stubEmployee(label = null)
        fixture.stubSuccess(cleared)

        whenn()
        fixture.sut(cleared.copy(label = "   "))

        then()
        verifySuspend { fixture.dataSource.updateEmployee(cleared) }
    }

    @Test
    fun `saves a label of the maximum length`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(label = "a".repeat(Employee.LABEL_MAX_LENGTH))
        fixture.stubSuccess(employee)

        whenn()
        val result = fixture.sut(employee)

        then()
        assertEquals(employee, result)
        verifySuspend { fixture.dataSource.saveEmployeesInDb(listOf(employee)) }
    }

    @Test
    fun `throws LabelTooLong when the label is longer than the maximum length`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employee = stubEmployee(label = "a".repeat(Employee.LABEL_MAX_LENGTH + 1))
        fixture.stubSuccess(employee)

        whenn()
        val result = runCatching { fixture.sut(employee) }

        then()
        assertIs<UpdateEmployee.Error.LabelTooLong>(result.exceptionOrNull())
        verifySuspend(VerifyMode.not) { fixture.dataSource.updateEmployee(any()) }
        verifySuspend(VerifyMode.not) {
            fixture.dataSource.updateEmployeePermissions(any(), any(), any())
        }
    }

    private companion object {
        val EXTRA_SUNDAY = ExtraWorkDay(
            date = LocalDate(2027, 1, 10),
            workingTime = listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))),
        )
        val OWN_SCHEDULE = WorkingSchedule(
            days = mapOf(
                DayOfWeek.MONDAY to DayOfWeekSchedule(
                    dayOfWeek = DayOfWeek.MONDAY,
                    workingTime = listOf(WorkHour(LocalTime(12, 0), LocalTime(20, 0))),
                    isActive = true,
                ),
            ),
            dayOffs = listOf(DayOffRange(LocalDate(2027, 1, 4), LocalDate(2027, 1, 8))),
        )
        val BUSINESS_SCHEDULE = WorkingSchedule(
            days = mapOf(
                DayOfWeek.TUESDAY to DayOfWeekSchedule(
                    dayOfWeek = DayOfWeek.TUESDAY,
                    workingTime = listOf(WorkHour(LocalTime(8, 0), LocalTime(16, 0))),
                    isActive = true,
                ),
            ),
            dayOffs = listOf(DayOffRange(LocalDate(2027, 2, 1), LocalDate(2027, 2, 1))),
        )
    }
}
