package me.bookk.feature.employees.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.domain.datasource.EmployeeDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class SaveServiceProvidersImplTest {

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
        val service = stubService(businessId)
        val dataSource = mock<EmployeeDataSource>()
        val saved = Capture.slot<List<Employee>>()
        val sut = SaveServiceProvidersImpl(dataSource)

        fun stubCachedEmployees(vararg employees: Employee) {
            every {
                dataSource.observeEmployeesDBChanges(businessId)
            } returns flowOf(employees.toList())
            everySuspend { dataSource.saveEmployeesInDb(capture(saved)) } returns Unit
        }
    }

    @Test
    fun `gives the service to the picked employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        val other = stubService(fixture.businessId)
        val picked = stubEmployee(fixture.businessId).copy(services = listOf(other))
        fixture.stubCachedEmployees(picked)

        whenn()
        fixture.sut(fixture.service, setOf(picked.id))

        then()
        assertEquals(
            listOf(picked.copy(services = listOf(other, fixture.service))),
            fixture.saved.get(),
        )
    }

    @Test
    fun `takes the service from the employees who are not picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val other = stubService(fixture.businessId)
        val dropped = stubEmployee(fixture.businessId)
            .copy(services = listOf(fixture.service, other))
        fixture.stubCachedEmployees(dropped)

        whenn()
        fixture.sut(fixture.service, emptySet())

        then()
        assertEquals(listOf(dropped.copy(services = listOf(other))), fixture.saved.get())
    }

    @Test
    fun `replaces an outdated copy of the service for a provider`() = runUnitTest {
        given()
        val fixture = Fixture()
        val provider = stubEmployee(fixture.businessId)
            .copy(services = listOf(fixture.service.copy(name = "Old name")))
        fixture.stubCachedEmployees(provider)

        whenn()
        fixture.sut(fixture.service, setOf(provider.id))

        then()
        assertEquals(listOf(provider.copy(services = listOf(fixture.service))), fixture.saved.get())
    }

    @Test
    fun `saves only the employees whose services change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val provider = stubEmployee(fixture.businessId).copy(services = listOf(fixture.service))
        val picked = stubEmployee(fixture.businessId)
        val untouched = stubEmployee(fixture.businessId)
        fixture.stubCachedEmployees(provider, picked, untouched)

        whenn()
        fixture.sut(fixture.service, setOf(provider.id, picked.id))

        then()
        assertEquals(listOf(picked.id), fixture.saved.get().map { it.id })
    }

    @Test
    fun `saves nothing when no employee changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val provider = stubEmployee(fixture.businessId).copy(services = listOf(fixture.service))
        fixture.stubCachedEmployees(provider, stubEmployee(fixture.businessId))

        whenn()
        fixture.sut(fixture.service, setOf(provider.id))

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveEmployeesInDb(any()) }
    }
}
