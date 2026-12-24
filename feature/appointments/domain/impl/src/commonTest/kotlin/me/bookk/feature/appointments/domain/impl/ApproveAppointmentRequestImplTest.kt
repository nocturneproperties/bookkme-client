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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import library.notifications.api.LocalNotificationManager
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import me.bookk.feature.business.domain.api.entity.WorkHour
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class ApproveAppointmentRequestImplTest {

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
        val requests = MutableStateFlow<List<AppointmentRequest>>(emptyList())
        val settings = MutableStateFlow<AppointmentSettings?>(null)
        val dataSource = mock<AppointmentRequestDataSource> {
            everySuspend { deleteAppointmentRequestsInDb(any()) } returns Unit
            every { observeAppointmentRequestsDBChanges(any()) } returns requests
        }
        val appointmentDataSource = mock<AppointmentDataSource> {
            everySuspend { saveAppointmentInDB(any()) } returns Unit
        }
        val conflictDataSource = stubConflictDataSource()
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(any()) } returns settings
        }
        val notificationManager = mock<LocalNotificationManager> {
            every { cancel(any()) } returns Unit
        }
        val sut = ApproveAppointmentRequestImpl(
            dataSource,
            stubRequestCache(dataSource, conflictDataSource),
            appointmentDataSource,
            conflictDataSource,
            getAppointmentSettings,
            notificationManager,
        )

        fun requestAt(appointment: Appointment, startsAfter: Duration): AppointmentRequest {
            return stubAppointmentRequest(businessId = appointment.businessId).copy(
                employee = appointment.employee,
                date = appointment.date.toInstant(TimeZone.currentSystemDefault()) + startsAfter,
            )
        }
    }

    @Test
    fun `returns appointment created from request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        val expected = stubAppointment()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } returns expected

        whenn()
        val result = fixture.sut(requestId)

        then()
        assertEquals(expected, result)
    }

    @Test
    fun `saves created appointment in DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        val created = stubAppointment()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } returns created

        whenn()
        fixture.sut(requestId)

        then()
        verifySuspend { fixture.appointmentDataSource.saveAppointmentInDB(created) }
    }

    @Test
    fun `removes approved request from DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } returns
            stubAppointment()

        whenn()
        fixture.sut(requestId)

        then()
        verifySuspend { fixture.dataSource.deleteAppointmentRequestsInDb(listOf(requestId)) }
    }

    @Test
    fun `throws AppointmentExists on APPOINTMENT_EXISTS error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.APPOINTMENT_EXISTS, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.AppointmentExists> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws AppointmentExists on EMPLOYEE_BUSY error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.EMPLOYEE_BUSY, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.AppointmentExists> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws DateNotAllowed on BUSINESS_DATE_NOT_ALLOWED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.BUSINESS_DATE_NOT_ALLOWED, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.DateNotAllowed> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws TimeNotAllowed on BUSINESS_TIME_NOT_ALLOWED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.TimeNotAllowed> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `tells the business hours of the day when the request is outside them`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            stubBookingError(AppointmentErrorCodes.BUSINESS_TIME_NOT_ALLOWED)

        whenn()
        val result = runCatching { fixture.sut(requestId) }

        then()
        val error = assertFailsWith<ApproveAppointmentRequest.Error.TimeNotAllowed> {
            result.getOrThrow()
        }
        assertEquals(listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))), error.workingHours)
    }

    @Test
    fun `tells the employee hours of the day when the request is outside them`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            stubBookingError(AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED)

        whenn()
        val result = runCatching { fixture.sut(requestId) }

        then()
        val error = assertFailsWith<ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed> {
            result.getOrThrow()
        }
        assertEquals(listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))), error.workingHours)
    }

    @Test
    fun `throws DateInPast on DATE_IN_PAST error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.DATE_IN_PAST, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.DateInPast> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws EmployeeDateNotAllowed on EMPLOYEE_DATE_NOT_ALLOWED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.EMPLOYEE_DATE_NOT_ALLOWED, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.EmployeeDateNotAllowed> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws EmployeeTimeNotAllowed on EMPLOYEE_TIME_NOT_ALLOWED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws EmployeeSuspended on BUSINESS_EMPLOYEE_SUSPENDED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.BUSINESS_EMPLOYEE_SUSPENDED, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.EmployeeSuspended> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `throws EmployeeNotFound on BUSINESS_EMPLOYEE_NOT_EXISTS error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS, "msg")

        whenn()
        then()
        assertFailsWith<ApproveAppointmentRequest.Error.EmployeeNotFound> {
            fixture.sut(requestId)
        }
    }

    @Test
    fun `cancels request notification after approving`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } returns
            stubAppointment()

        whenn()
        fixture.sut(requestId)

        then()
        verifySuspend(VerifyMode.order) {
            fixture.dataSource.deleteAppointmentRequestsInDb(listOf(requestId))
            fixture.notificationManager.cancel("appointment_request:$requestId")
        }
    }

    @Test
    fun `cancels request notification when request is already approved`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.REQUEST_ALREADY_APPROVED, "msg")

        whenn()
        runCatching { fixture.sut(requestId) }

        then()
        verify { fixture.notificationManager.cancel("appointment_request:$requestId") }
    }

    @Test
    fun `cancels request notification when request is already declined`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.REQUEST_ALREADY_DECLINED, "msg")

        whenn()
        runCatching { fixture.sut(requestId) }

        then()
        verify { fixture.notificationManager.cancel("appointment_request:$requestId") }
    }

    @Test
    fun `throws AlreadyApproved on REQUEST_ALREADY_APPROVED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.REQUEST_ALREADY_APPROVED, "msg")

        whenn()
        val result = runCatching { fixture.sut(Uuid.random()) }

        then()
        assertFailsWith<ApproveAppointmentRequest.Error.AlreadyApproved> { result.getOrThrow() }
    }

    @Test
    fun `throws AlreadyDeclined on REQUEST_ALREADY_DECLINED error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.REQUEST_ALREADY_DECLINED, "msg")

        whenn()
        val result = runCatching { fixture.sut(Uuid.random()) }

        then()
        assertFailsWith<ApproveAppointmentRequest.Error.AlreadyDeclined> { result.getOrThrow() }
    }

    @Test
    fun `removes an already handled request from DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.REQUEST_ALREADY_DECLINED, "msg")

        whenn()
        runCatching { fixture.sut(requestId) }

        then()
        verifySuspend { fixture.dataSource.deleteAppointmentRequestsInDb(listOf(requestId)) }
    }

    @Test
    fun `throws EmployeeLeaving on EMPLOYEE_LEAVING error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.EMPLOYEE_LEAVING, "msg")

        whenn()
        val result = runCatching { fixture.sut(Uuid.random()) }

        then()
        assertFailsWith<ApproveAppointmentRequest.Error.EmployeeLeaving> { result.getOrThrow() }
    }

    @Test
    fun `keeps request notification when approval fails for another reason`() = runUnitTest {
        given()
        val fixture = Fixture()
        val requestId = Uuid.random()
        everySuspend { fixture.dataSource.createAppointmentFromRequest(requestId) } throws
            DomainError.BusinessError(AppointmentErrorCodes.DATE_IN_PAST, "msg")

        whenn()
        runCatching { fixture.sut(requestId) }

        then()
        verify(VerifyMode.not) { fixture.notificationManager.cancel(any()) }
    }

    @Test
    fun `blocks the other stored requests the new appointment takes the time of`() = runUnitTest {
        given()
        val fixture = Fixture()
        val created = stubAppointment()
        val overlapping = fixture.requestAt(created, startsAfter = 15.minutes)
        val tooClose = fixture.requestAt(created, startsAfter = 40.minutes)
        val free = fixture.requestAt(created, startsAfter = 45.minutes)
        fixture.requests.value = listOf(overlapping, tooClose, free)
        fixture.settings.value = AppointmentSettings.stub().copy(inBetweenBreakInMinutes = 15)
        everySuspend { fixture.dataSource.createAppointmentFromRequest(any()) } returns created

        whenn()
        fixture.sut(Uuid.random())

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.conflictDataSource.replaceConflictsInDb(
                listOf(overlapping, tooClose).map { it.copy(conflicts = listOf(created)) },
            )
        }
    }

    @Test
    fun `keeps the earlier conflicts of a request the new appointment blocks`() = runUnitTest {
        given()
        val fixture = Fixture()
        val created = stubAppointment()
        val earlier = stubAppointment()
        val request = fixture.requestAt(created, startsAfter = 0.minutes)
        fixture.requests.value = listOf(request)
        every { fixture.conflictDataSource.observeConflictsInDb(any()) } returns
            flowOf(mapOf(request.id to listOf(earlier)))
        everySuspend { fixture.dataSource.createAppointmentFromRequest(any()) } returns created

        whenn()
        fixture.sut(Uuid.random())

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.conflictDataSource.replaceConflictsInDb(
                listOf(request.copy(conflicts = listOf(earlier, created))),
            )
        }
    }
}
