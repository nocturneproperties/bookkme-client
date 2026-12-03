package me.bookk.feature.employees.domain.impl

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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
            everySuspend { deleteEmployeesInDb(any()) } returns Unit
        }
        val sut = GetEmployeeImpl(dataSource)
    }

    @Test
    fun `emits the stored employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.dataSource.observeEmployeeInDb(fixture.employee.id) } returns
            flowOf(fixture.employee)

        whenn()
        val result = fixture.sut.flow(fixture.employee.id).first()

        then()
        assertEquals(fixture.employee, result)
    }

    @Test
    fun `stores the fetched employee on refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.dataSource.fetchEmployee(fixture.employee.businessId, fixture.employee.id)
        } returns fixture.employee

        whenn()
        fixture.sut.refresh(fixture.employee.businessId, fixture.employee.id)

        then()
        verifySuspend { fixture.dataSource.saveEmployeesInDb(listOf(fixture.employee)) }
    }

    @Test
    fun `throws NotFound on refresh when the employee no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.fetchEmployee(any(), any()) } throws
            BusinessError(200024, "Employee not found")

        whenn()
        val result = runCatching {
            fixture.sut.refresh(fixture.employee.businessId, fixture.employee.id)
        }

        then()
        assertFailsWith<GetEmployee.Error.NotFound> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveEmployeesInDb(any()) }
    }

    @Test
    fun `removes the stored employee when it no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.fetchEmployee(any(), any()) } throws
            BusinessError(200024, "Employee not found")

        whenn()
        runCatching { fixture.sut.refresh(fixture.employee.businessId, fixture.employee.id) }

        then()
        verifySuspend { fixture.dataSource.deleteEmployeesInDb(listOf(fixture.employee.id)) }
    }

    @Test
    fun `rethrows other fetch errors on refresh and keeps the stored employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.fetchEmployee(any(), any()) } throws
            IllegalStateException()

        whenn()
        val result = runCatching {
            fixture.sut.refresh(fixture.employee.businessId, fixture.employee.id)
        }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.dataSource.deleteEmployeesInDb(any()) }
    }
}
