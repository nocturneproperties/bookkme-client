package me.bookk.feature.services.domain.impl.service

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
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.employees.domain.api.SaveServiceProviders
import me.bookk.feature.services.domain.api.service.EditService
import me.bookk.feature.services.domain.datasource.ServiceDataSource
import me.bookk.feature.services.domain.impl.stubService
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class EditServiceImplTest {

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
        val sut = EditServiceImpl(dataSource, saveServiceProviders)
    }

    @Test
    fun `returns edited service from datasource`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val updated = service.copy(name = "Color")
        everySuspend { fixture.dataSource.editService(service, any()) } returns updated
        everySuspend { fixture.dataSource.saveServiceInDB(updated) } returns Unit

        whenn()
        val result = fixture.sut(service, null)

        then()
        assertEquals(updated, result)
    }

    @Test
    fun `saves edited service in DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val updated = service.copy(name = "Color")
        everySuspend { fixture.dataSource.editService(service, any()) } returns updated
        everySuspend { fixture.dataSource.saveServiceInDB(updated) } returns Unit

        whenn()
        fixture.sut(service, null)

        then()
        verifySuspend { fixture.dataSource.saveServiceInDB(updated) }
    }

    @Test
    fun `sends trimmed name to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val input = stubService().copy(name = "  Haircut \n")
        val trimmed = input.copy(name = "Haircut")
        everySuspend { fixture.dataSource.editService(trimmed, any()) } returns trimmed
        everySuspend { fixture.dataSource.saveServiceInDB(trimmed) } returns Unit

        whenn()
        fixture.sut(input, null)

        then()
        verifySuspend { fixture.dataSource.editService(trimmed, any()) }
    }

    @Test
    fun `maps backend error 200007 to NameAlreadyExists`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200007, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), null) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.EditService.Error.NameAlreadyExists,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200008 to InvalidName`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200008, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), null) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.EditService.Error.InvalidName,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200012 to GroupNotFound`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200012, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), null) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.EditService.Error.GroupNotFound,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200037 to InvalidPricePrecision`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200037, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), null) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.EditService.Error.InvalidPricePrecision,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200038 to InvalidBusinessCurrency`() = runUnitTest {
        given()
        val fixture = Fixture()

        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200038, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), null) }

        then()
        assertFailsWith<
            me.bookk.feature.services.domain.api.service.EditService.Error.InvalidBusinessCurrency,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `saves the picked employees as providers of the edited service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val saved = service.copy(name = "Saved")
        val ids = setOf(Uuid.random())
        everySuspend { fixture.dataSource.editService(service, any()) } returns saved
        everySuspend { fixture.dataSource.saveServiceInDB(saved) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.saveServiceProviders(saved, ids) }
    }

    @Test
    fun `keeps the cached providers when the employees are unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        everySuspend { fixture.dataSource.editService(service, any()) } returns service
        everySuspend { fixture.dataSource.saveServiceInDB(service) } returns Unit

        whenn()
        fixture.sut(service, null)

        then()
        verifySuspend(VerifyMode.not) { fixture.saveServiceProviders(any(), any()) }
    }

    @Test
    fun `maps backend error 200058 to TooManyEmployees`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200058, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), setOf(Uuid.random())) }

        then()
        assertFailsWith<EditService.Error.TooManyEmployees> { result.getOrThrow() }
    }

    @Test
    fun `maps backend error 200059 to EmployeeNotFound`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.editService(any(), any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200059, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubService(), setOf(Uuid.random())) }

        then()
        assertFailsWith<EditService.Error.EmployeeNotFound> { result.getOrThrow() }
    }

    @Test
    fun `sends the employees who provide the service to the backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val ids = setOf(Uuid.random())
        everySuspend { fixture.dataSource.editService(service, any()) } returns service
        everySuspend { fixture.dataSource.saveServiceInDB(service) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.dataSource.editService(service, ids) }
    }

    @Test
    fun `sends an empty employee list to take the service from everyone`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val ids = emptySet<Uuid>()
        everySuspend { fixture.dataSource.editService(service, any()) } returns service
        everySuspend { fixture.dataSource.saveServiceInDB(service) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.dataSource.editService(service, emptySet()) }
    }

    @Test
    fun `sends no employee list to keep who provides the service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val ids = null
        everySuspend { fixture.dataSource.editService(service, any()) } returns service
        everySuspend { fixture.dataSource.saveServiceInDB(service) } returns Unit
        everySuspend { fixture.saveServiceProviders(any(), any()) } returns Unit

        whenn()
        fixture.sut(service, ids)

        then()
        verifySuspend { fixture.dataSource.editService(service, null) }
    }
}
