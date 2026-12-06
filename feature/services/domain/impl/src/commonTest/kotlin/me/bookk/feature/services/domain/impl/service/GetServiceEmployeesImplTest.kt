package me.bookk.feature.services.domain.impl.service

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee
import me.bookk.feature.services.domain.impl.stubBusiness
import me.bookk.feature.services.domain.impl.stubEmployee
import me.bookk.feature.services.domain.impl.stubService
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class GetServiceEmployeesImplTest {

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
        val businessId = Uuid.random()
        val ownEmployeeId = Uuid.random()
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges>()
        val getEmployees = mock<GetEmployees>()
        val sut = GetServiceEmployeesImpl(observeUserBusinessesChanges, getEmployees)

        fun stubBusinesses(vararg businesses: Business) {
            every { observeUserBusinessesChanges.invoke() } returns flowOf(businesses.toList())
        }

        fun stubAccess(employees: ResourcePermission, employeeId: Uuid? = ownEmployeeId) {
            stubBusinesses(
                stubBusiness(id = businessId, employees = employees, employeeId = employeeId),
            )
        }

        fun stubManager() {
            stubAccess(ResourcePermission(view = true, update = true))
        }

        fun stubViewer(employeeId: Uuid? = ownEmployeeId) {
            stubAccess(ResourcePermission(view = true), employeeId)
        }

        fun stubCachedEmployees(vararg employees: Employee) {
            every { getEmployees.flow() } returns flowOf(employees.toList())
        }
    }

    @Test
    fun `lists every employee of the business when the user can update employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubManager()
        val first = stubEmployee(fixture.businessId)
        val second = stubEmployee(fixture.businessId)
        fixture.stubCachedEmployees(first, second)

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(listOf(first.id, second.id), result.map { it.id })
    }

    @Test
    fun `describes an employee by full name, label and provided services`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubManager()
        val service = stubService(fixture.businessId)
        val employee = stubEmployee(fixture.businessId, services = listOf(service))
        fixture.stubCachedEmployees(employee)

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(
            listOf(
                ServiceEmployee(
                    id = employee.id,
                    fullName = "Anna Kowalska",
                    label = "Stylist",
                    serviceIds = setOf(service.id),
                    isCurrentUser = false,
                    isPickable = true,
                ),
            ),
            result,
        )
    }

    @Test
    fun `leaves out employees of another business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubManager()
        val own = stubEmployee(fixture.businessId)
        fixture.stubCachedEmployees(own, stubEmployee(Uuid.random()))

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(listOf(own.id), result.map { it.id })
    }

    @Test
    fun `marks the employee of the current user`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubManager()
        val own = stubEmployee(fixture.businessId, id = fixture.ownEmployeeId)
        val other = stubEmployee(fixture.businessId)
        fixture.stubCachedEmployees(own, other)

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(listOf(true, false), result.map { it.isCurrentUser })
    }

    @Test
    fun `lets the user pick every employee when they can update employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubManager()
        val own = stubEmployee(fixture.businessId, id = fixture.ownEmployeeId)
        val other = stubEmployee(fixture.businessId)
        fixture.stubCachedEmployees(own, other)

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(listOf(true, true), result.map { it.isPickable })
    }

    @Test
    fun `lets the user pick only themselves when they can only view employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubViewer()
        val own = stubEmployee(fixture.businessId, id = fixture.ownEmployeeId)
        val other = stubEmployee(fixture.businessId)
        fixture.stubCachedEmployees(own, other)

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(
            listOf(own.id to true, other.id to false),
            result.map {
                it.id to it.isPickable
            },
        )
    }

    @Test
    fun `lists nobody when the user can only view employees and is not one of them`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.stubViewer(employeeId = null)

            whenn()
            val result = fixture.sut.flow(fixture.businessId).first()

            then()
            assertEquals(emptyList(), result)
        }

    @Test
    fun `lists nobody when the user cannot view employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubAccess(ResourcePermission())

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(emptyList(), result)
    }

    @Test
    fun `lists nobody when the business is not cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubBusinesses()

        whenn()
        val result = fixture.sut.flow(fixture.businessId).first()

        then()
        assertEquals(emptyList(), result)
    }

    @Test
    fun `refreshes every employee when the user can update employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubManager()
        everySuspend { fixture.getEmployees.refresh(fixture.businessId) } returns emptyList()

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        verifySuspend { fixture.getEmployees.refresh(fixture.businessId) }
    }

    @Test
    fun `refreshes every employee when the user can only view employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubViewer()
        everySuspend { fixture.getEmployees.refresh(fixture.businessId) } returns emptyList()

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        verifySuspend { fixture.getEmployees.refresh(fixture.businessId) }
    }

    @Test
    fun `refreshes nothing when the user cannot view employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubAccess(ResourcePermission())

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        verifySuspend(VerifyMode.not) { fixture.getEmployees.refresh(any()) }
    }
}
