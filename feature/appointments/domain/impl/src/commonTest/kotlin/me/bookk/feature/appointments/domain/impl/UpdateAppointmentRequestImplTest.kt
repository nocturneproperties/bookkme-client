package me.bookk.feature.appointments.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime
import library.notifications.api.LocalNotificationManager
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.UpdateAppointmentRequest.Error
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import me.bookk.feature.business.domain.api.entity.WorkHour
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateAppointmentRequestImplTest {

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
        val edited = stubAppointmentRequest()
        val dataSource = mock<AppointmentRequestDataSource> {
            everySuspend { saveAppointmentRequestsInDB(any()) } returns Unit
            everySuspend { deleteAppointmentRequestsInDb(any()) } returns Unit
        }
        val notificationManager = mock<LocalNotificationManager> {
            every { cancel(any()) } returns Unit
        }
        val sut = UpdateAppointmentRequestImpl(
            dataSource,
            stubRequestCache(dataSource),
            notificationManager,
        )

        fun rejectWith(error: Throwable) {
            everySuspend { dataSource.updateAppointmentRequest(any()) } throws error
        }

        suspend fun errorFor(code: Int): Throwable? {
            rejectWith(DomainError.BusinessError(code, "rejected"))
            return runCatching { sut(edited) }.exceptionOrNull()
        }
    }

    @Test
    fun `returns the request updated by the server`() = runUnitTest {
        given()
        val fixture = Fixture()
        val updated = fixture.edited.copy(note = "From server")
        everySuspend { fixture.dataSource.updateAppointmentRequest(fixture.edited) } returns updated

        whenn()
        val result = fixture.sut(fixture.edited)

        then()
        assertEquals(updated, result)
    }

    @Test
    fun `stores the request updated by the server`() = runUnitTest {
        given()
        val fixture = Fixture()
        val updated = fixture.edited.copy(note = "From server")
        everySuspend { fixture.dataSource.updateAppointmentRequest(fixture.edited) } returns updated

        whenn()
        fixture.sut(fixture.edited)

        then()
        verifySuspend { fixture.dataSource.saveAppointmentRequestsInDB(listOf(updated)) }
    }

    @Test
    fun `keeps the stored request when the update fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rejectWith(DomainError.NoConnectionError(IllegalStateException()))

        whenn()
        val result = runCatching { fixture.sut(fixture.edited) }

        then()
        assertFailsWith<DomainError.NoConnectionError> { result.getOrThrow() }
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.dataSource.saveAppointmentRequestsInDB(any())
        }
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.dataSource.deleteAppointmentRequestsInDb(any())
        }
    }

    @Test
    fun `maps every rejection of the server to its error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val expected: Map<Int, KClass<out Error>> = mapOf(
            AppointmentErrorCodes.DATE_IN_PAST to Error.DateInPast::class,
            AppointmentErrorCodes.SERVICE_SELECTION_INVALID to Error.InvalidServiceSelection::class,
            AppointmentErrorCodes.BUSINESS_QUOTE_SERVICE_NOT_FOUND to Error.ServiceNotFound::class,
            AppointmentErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS to Error.EmployeeNotFound::class,
            AppointmentErrorCodes.BUSINESS_EMPLOYEE_SUSPENDED to Error.EmployeeSuspended::class,
            AppointmentErrorCodes.EMPLOYEE_LEAVING to Error.EmployeeLeaving::class,
            AppointmentErrorCodes.TRANSACTION_CONFLICT to Error.ConcurrentModification::class,
            AppointmentErrorCodes.BUSINESS_DATE_NOT_ALLOWED to Error.DateIsNotAllowed::class,
            AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED to Error.TimeIsNotAllowed::class,
            AppointmentErrorCodes.EMPLOYEE_DATE_NOT_ALLOWED to
                Error.EmployeeDateIsNotAllowed::class,
            AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED to
                Error.EmployeeTimeIsNotAllowed::class,
            AppointmentErrorCodes.EMPLOYEE_BUSY to Error.AppointmentOverlap::class,
            AppointmentErrorCodes.APPOINTMENT_EXISTS to Error.AppointmentOverlap::class,
            AppointmentErrorCodes.REQUEST_ALREADY_APPROVED to Error.AlreadyApproved::class,
            AppointmentErrorCodes.REQUEST_ALREADY_DECLINED to Error.AlreadyDeclined::class,
        )

        whenn()
        val errors = expected.keys.associateWith { fixture.errorFor(it)?.let { e -> e::class } }

        then()
        assertEquals<Map<Int, KClass<*>?>>(expected, errors)
    }

    @Test
    fun `tells the business hours of the day when the new time is outside them`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rejectWith(stubBookingError(AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED))

        whenn()
        val result = runCatching { fixture.sut(fixture.edited) }

        then()
        val error = assertFailsWith<Error.TimeIsNotAllowed> { result.getOrThrow() }
        assertEquals(listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))), error.workingHours)
    }

    @Test
    fun `tells the employee hours of the day when the new time is outside them`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rejectWith(stubBookingError(AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED))

        whenn()
        val result = runCatching { fixture.sut(fixture.edited) }

        then()
        val error = assertFailsWith<Error.EmployeeTimeIsNotAllowed> { result.getOrThrow() }
        assertEquals(listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))), error.workingHours)
    }

    @Test
    fun `tells that a missing or inaccessible request is not found`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.rejectWith(DomainError.NotFound(IllegalStateException()))

        whenn()
        val result = runCatching { fixture.sut(fixture.edited) }

        then()
        assertFailsWith<Error.RequestNotFound> { result.getOrThrow() }
    }

    @Test
    fun `forgets a request that was already handled`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.errorFor(AppointmentErrorCodes.REQUEST_ALREADY_DECLINED)

        then()
        verifySuspend {
            fixture.dataSource.deleteAppointmentRequestsInDb(listOf(fixture.edited.id))
        }
        verify { fixture.notificationManager.cancel("appointment_request:${fixture.edited.id}") }
    }
}
