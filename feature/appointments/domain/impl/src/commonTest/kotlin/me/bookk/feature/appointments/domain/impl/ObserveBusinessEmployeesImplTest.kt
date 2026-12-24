package me.bookk.feature.appointments.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ObserveBusinessEmployeesImplTest {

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
        val getEmployees = mock<GetEmployees>()
        val sut = ObserveBusinessEmployeesImpl(getEmployees)

        fun employee(name: String, lastName: String, suspended: Boolean = false) = Employee(
            id = Uuid.random(),
            businessId = Uuid.random(),
            name = name,
            lastName = lastName,
            phone = null,
            email = null,
            userId = Uuid.random(),
            services = emptyList(),
            schedule = WorkingSchedule(),
            createdAt = Instant.fromEpochMilliseconds(0),
            permissions = BusinessPermissions(
                business = ResourcePermission(),
                employees = ResourcePermission(),
                clients = ResourcePermission(),
                services = ResourcePermission(),
                appointments = ResourcePermission(),
            ),
            suspendedAt = if (suspended) Instant.fromEpochMilliseconds(1) else null,
            label = null,
            scheduleFollowing = ScheduleFollowing.OWN,
        )
    }

    @Test
    fun `emits a snapshot of every cached employee of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val anna = fixture.employee("Anna", "Kowalska")
        val oleh = fixture.employee("Oleh", "Melnyk", suspended = true)
        every { fixture.getEmployees.flow() } returns flowOf(listOf(anna, oleh))

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(
            listOf(
                EmployeeSnapshot(anna.id, anna.userId, "Anna Kowalska"),
                EmployeeSnapshot(oleh.id, oleh.userId, "Oleh Melnyk"),
            ),
            result,
        )
    }
}
