package me.bookk.feature.services.domain.impl.service

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.employees.domain.api.SaveServiceProviders
import me.bookk.feature.services.domain.api.service.CreateService
import me.bookk.feature.services.domain.datasource.ServiceDataSource
import me.bookk.feature.services.domain.impl.stubService
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class CreateServiceImplTest {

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
        val dataSource = mock<ServiceDataSource>()
        val saveServiceProviders = mock<SaveServiceProviders>()
        val sut = CreateServiceImpl(dataSource, saveServiceProviders)
    }

    @Test
    fun `returns created service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val input = stubService()
        val created = input.copy(id = kotlin.uuid.Uuid.random())
        everySuspend { fixture.dataSource.createService(input, any()) } returns created
        everySuspend { fixture.dataSource.saveServiceInDB(created) } returns Unit

        whenn()
        val result = fixture.sut(input, emptySet())

        then()
        assertEquals(created, result)
    }

    @Test
    fun `saves created service in DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val input = stubService()
        everySuspend { fixture.dataSource.createService(input, any()) } returns input
        everySuspend { fixture.dataSource.saveServiceInDB(input) } returns Unit

        whenn()
        fixture.sut(input, emptySet())

        then()
        verifySuspend { fixture.dataSource.saveServiceInDB(input) }
    }

    @Test
    fun `sends trimmed name to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val input = stubService().copy(name = "  Haircut \n")
        val trimmed = input.copy(name = "Haircut")
        everySuspend { fixture.dataSource.createService(trimmed, any()) } returns trimmed
        everySuspend { fixture.dataSource.saveServiceInDB(trimmed) } returns Unit

        whenn()
        fixture.sut(input, emptySet())

        then()
        verifySuspend { fixture.dataSource.createService(trimmed, any()) }
    }

    @Test
    fun `maps backend error 200007 to NameAlreadyExists`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200007, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), emptySet()) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.CreateService.Error.NameAlreadyExists,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200008 to InvalidName`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200008, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), emptySet()) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.CreateService.Error.InvalidName,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200012 to GroupNotFound`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200012, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), emptySet()) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.CreateService.Error.GroupNotFound,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200037 to InvalidPricePrecision`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200037, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), emptySet()) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.CreateService.Error.InvalidPricePrecision,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200038 to InvalidBusinessCurrency`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200038, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), emptySet()) }

        then()
        assertFailsWith<
            CreateService.Error.InvalidBusinessCurrency,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200047 to ServicesLimitReached`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200047, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), emptySet()) }

        then()
        assertFailsWith<CreateService.Error.ServicesLimitReached> { result.getOrThrow() }
    }

    @Test
    fun `saves the picked employees as providers of the created service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val saved = service.copy(name = "Saved")
        val ids = setOf(Uuid.random())
        everySuspend { fixture.dataSource.createService(service, any()) } returns saved
        everySuspend { fixture.dataSource.saveServiceInDB(saved) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.saveServiceProviders(saved, ids) }
    }

    @Test
    fun `maps backend error 200058 to TooManyEmployees`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200058, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), setOf(Uuid.random())) }

        then()
        assertFailsWith<CreateService.Error.TooManyEmployees> { result.getOrThrow() }
    }

    @Test
    fun `maps backend error 200059 to EmployeeNotFound`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.createService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200059, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), setOf(Uuid.random())) }

        then()
        assertFailsWith<CreateService.Error.EmployeeNotFound> { result.getOrThrow() }
    }

    @Test
    fun `sends the picked employees to the backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val ids = setOf(Uuid.random(), Uuid.random())
        everySuspend { fixture.dataSource.createService(service, any()) } returns service
        everySuspend { fixture.dataSource.saveServiceInDB(service) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.dataSource.createService(service, ids) }
    }

    @Test
    fun `sends no employee list when nobody is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val ids = emptySet<Uuid>()
        everySuspend { fixture.dataSource.createService(service, any()) } returns service
        everySuspend { fixture.dataSource.saveServiceInDB(service) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.dataSource.createService(service, null) }
    }
}
