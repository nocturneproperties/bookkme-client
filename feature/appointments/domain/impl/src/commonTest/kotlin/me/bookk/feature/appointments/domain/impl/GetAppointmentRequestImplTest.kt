package me.bookk.feature.appointments.domain.impl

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
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.GetAppointmentRequest
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.uuid.Uuid
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class GetAppointmentRequestImplTest {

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
        val request = stubAppointmentRequest()
        val dataSource = mock<AppointmentRequestDataSource> {
            everySuspend { saveAppointmentRequestsInDB(any()) } returns Unit
        }
        val sut = GetAppointmentRequestImpl(dataSource, stubRequestCache(dataSource))
    }

    @Test
    fun `emits the stored request`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.dataSource.observeAppointmentRequestInDb(fixture.request.id) } returns
            flowOf(fixture.request)

        whenn()
        val result = fixture.sut.flow(fixture.request.id).first()

        then()
        assertEquals(fixture.request, result)
    }

    @Test
    fun `emits null when the request is not stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        every { fixture.dataSource.observeAppointmentRequestInDb(id) } returns flowOf(null)

        whenn()
        val result = fixture.sut.flow(id).first()

        then()
        assertNull(result)
    }

    @Test
    fun `saves the fetched request`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.dataSource.getAppointmentRequestFromRemote(fixture.request.id)
        } returns fixture.request

        whenn()
        fixture.sut.refresh(fixture.request.id)

        then()
        verifySuspend { fixture.dataSource.saveAppointmentRequestsInDB(listOf(fixture.request)) }
    }

    @Test
    fun `keeps the stored request when the fetch fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getAppointmentRequestFromRemote(any()) } throws
            IllegalStateException("offline")

        whenn()
        val result = runCatching { fixture.sut.refresh(fixture.request.id) }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.dataSource.saveAppointmentRequestsInDB(any())
        }
    }

    @Test
    fun `tells that a missing or inaccessible request is not found`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getAppointmentRequestFromRemote(any()) } throws
            DomainError.NotFound(IllegalStateException())

        whenn()
        val result = runCatching { fixture.sut.refresh(fixture.request.id) }

        then()
        assertFailsWith<GetAppointmentRequest.Error.NotFound> { result.getOrThrow() }
    }
}
