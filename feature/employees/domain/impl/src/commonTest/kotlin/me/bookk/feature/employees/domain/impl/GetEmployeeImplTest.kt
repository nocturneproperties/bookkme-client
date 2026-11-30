package me.bookk.feature.employees.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.domain.entity.Error.BusinessError
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.employees.domain.api.GetEmployee
import me.bookk.feature.employees.domain.datasource.EmployeeDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class GetEmployeeImplTest {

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
        val employee = stubEmployee()
        val dataSource = mock<EmployeeDataSource> {
            everySuspend { saveEmployeesInDb(any()) } returns Unit
        }
        val sut = GetEmployeeImpl(dataSource)
    }

    @Test
    fun `returns the stored employee without fetching it`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEmployeeFromDb(fixture.employee.id) } returns
            fixture.employee

        whenn()
        val result = fixture.sut(fixture.employee.businessId, fixture.employee.id)

        then()
        assertEquals(fixture.employee, result)
        verifySuspend(VerifyMode.not) { fixture.dataSource.fetchEmployee(any(), any()) }
    }

    @Test
    fun `fetches and stores the employee when it is not stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEmployeeFromDb(any()) } returns null
        everySuspend {
            fixture.dataSource.fetchEmployee(fixture.employee.businessId, fixture.employee.id)
        } returns fixture.employee

        whenn()
        val result = fixture.sut(fixture.employee.businessId, fixture.employee.id)

        then()
        assertEquals(fixture.employee, result)
        verifySuspend { fixture.dataSource.saveEmployeesInDb(listOf(fixture.employee)) }
    }

    @Test
    fun `throws NotFound when the employee no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEmployeeFromDb(any()) } returns null
        everySuspend { fixture.dataSource.fetchEmployee(any(), any()) } throws
            BusinessError(200024, "Employee not found")

        whenn()
        val result = runCatching {
            fixture.sut(fixture.employee.businessId, fixture.employee.id)
        }

        then()
        assertFailsWith<GetEmployee.Error.NotFound> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveEmployeesInDb(any()) }
    }

    @Test
    fun `rethrows other fetch errors`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEmployeeFromDb(any()) } returns null
        everySuspend { fixture.dataSource.fetchEmployee(any(), any()) } throws
            IllegalStateException()

        whenn()
        val result = runCatching {
            fixture.sut(fixture.employee.businessId, fixture.employee.id)
        }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
    }
}
