package me.bookk.feature.appointments.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.BusinessServerError
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.dao.AppointmentDao
import me.bookk.database.dao.AppointmentRequestDao
import me.bookk.feature.appointments.data.remote.model.BookingServerErrorRemote
import me.bookk.feature.appointments.data.remote.model.TimeSlotRemote
import me.bookk.feature.appointments.data.remote.model.WorkHourRemote
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestDraft
import me.bookk.feature.appointments.domain.api.entity.BookingError
import me.bookk.feature.appointments.domain.api.entity.InstantAppointmentDraft
import me.bookk.feature.appointments.domain.api.entity.RequestedService
import me.bookk.feature.business.domain.api.entity.WorkHour
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class BookingErrorHttpTest {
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
        val provider = mock<PreferenceProvider>()
        val preferences = mock<Preferences>()
        val dao = mock<AppointmentDao>()
        val requestDao = mock<AppointmentRequestDao>()
        val id = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val draft = InstantAppointmentDraft(
            id,
            id,
            listOf(RequestedService(id, 1)),
            Instant.parse("2026-11-05T19:00:00Z"),
            "",
            "offer",
            id,
        )

        init {
            every { provider.get(any()) } returns preferences
        }

        val requestDraft = AppointmentRequestDraft(
            id,
            id,
            listOf(RequestedService(id, 1)),
            Instant.parse("2026-11-05T19:00:00Z"),
            "",
            "offer",
        )

        fun dataSourceAnswering(
            status: HttpStatusCode,
            body: ByteArray,
        ): CommonAppointmentDataSource {
            return CommonAppointmentDataSource(clientAnswering(status, body), dao, provider)
        }

        fun requestDataSourceAnswering(
            status: HttpStatusCode,
            body: ByteArray,
        ): CommonAppointmentRequestDataSource {
            return CommonAppointmentRequestDataSource(
                clientAnswering(status, body),
                requestDao,
                provider,
            )
        }

        private fun clientAnswering(status: HttpStatusCode, body: ByteArray): HttpClient {
            return HttpClient(
                MockEngine {
                    respond(
                        body,
                        status,
                        headersOf(
                            HttpHeaders.ContentType,
                            ContentType.Application.ProtoBuf.toString(),
                        ),
                    )
                },
            ) {
                expectSuccess = true
                install(Resources)
                install(ContentNegotiation) { protobuf(dataSerializer) }
                defaultRequest { contentType(ContentType.Application.ProtoBuf) }
            }
        }
    }

    private fun bookingErrorBody(): ByteArray {
        return dataSerializer.encodeToByteArray(
            BookingServerErrorRemote.serializer(),
            BookingServerErrorRemote(
                errorCode = AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED,
                message = "Outside working hours",
                conflicts = listOf(
                    TimeSlotRemote(
                        Instant.parse("2026-11-05T18:00:00Z"),
                        Instant.parse("2026-11-05T19:30:00Z"),
                    ),
                ),
                breakMinutes = 10,
                workingHours = listOf(
                    WorkHourRemote(LocalTime(10, 0), LocalTime(14, 0)),
                    WorkHourRemote(LocalTime(15, 0), LocalTime(18, 0)),
                ),
            ),
        )
    }

    @Test
    fun `creating an appointment outside working hours tells the hours of the day`() = runUnitTest {
        given()
        val fixture = Fixture()
        val dataSource = fixture.dataSourceAnswering(
            HttpStatusCode.UnprocessableEntity,
            bookingErrorBody(),
        )

        whenn()
        val result = runCatching { dataSource.createAppointment(fixture.draft) }.exceptionOrNull()

        then()
        assertIs<BookingError>(result)
        assertEquals(AppointmentErrorCodes.EMPLOYEE_TIME_NOT_ALLOWED, result.errorCode)
        assertEquals(
            listOf(
                WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
            ),
            result.workingHours,
        )
    }

    @Test
    fun `updating an appointment outside working hours tells the hours of the day`() = runUnitTest {
        given()
        val fixture = Fixture()
        val dataSource = fixture.dataSourceAnswering(
            HttpStatusCode.UnprocessableEntity,
            bookingErrorBody(),
        )

        whenn()
        val result = runCatching {
            dataSource.updateAppointment(Appointment.stub())
        }.exceptionOrNull()

        then()
        assertIs<BookingError>(result)
        assertEquals(
            listOf(
                WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
            ),
            result.workingHours,
        )
    }

    @Test
    fun `approving a request outside working hours tells the hours of the day`() = runUnitTest {
        given()
        val fixture = Fixture()
        val dataSource = fixture.requestDataSourceAnswering(
            HttpStatusCode.UnprocessableEntity,
            bookingErrorBody(),
        )

        whenn()
        val result = runCatching {
            dataSource.createAppointmentFromRequest(fixture.id)
        }.exceptionOrNull()

        then()
        assertIs<BookingError>(result)
        assertEquals(
            listOf(
                WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
            ),
            result.workingHours,
        )
    }

    @Test
    fun `updating a request outside working hours tells the hours of the day`() = runUnitTest {
        given()
        val fixture = Fixture()
        val dataSource = fixture.requestDataSourceAnswering(
            HttpStatusCode.UnprocessableEntity,
            bookingErrorBody(),
        )

        whenn()
        val result = runCatching {
            dataSource.updateAppointmentRequest(AppointmentRequest.stub())
        }.exceptionOrNull()

        then()
        assertIs<BookingError>(result)
        assertEquals(
            listOf(
                WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
            ),
            result.workingHours,
        )
    }

    @Test
    fun `requesting a booking outside working hours tells the hours of the day`() = runUnitTest {
        given()
        val fixture = Fixture()
        val dataSource = fixture.requestDataSourceAnswering(
            HttpStatusCode.UnprocessableEntity,
            bookingErrorBody(),
        )

        whenn()
        val result = runCatching {
            dataSource.createAppointmentRequest(fixture.requestDraft)
        }.exceptionOrNull()

        then()
        assertIs<BookingError>(result)
        assertEquals(
            listOf(
                WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
            ),
            result.workingHours,
        )
    }

    @Test
    fun `keeps a forbidden answer of a booking route a plain business error`() = runUnitTest {
        given()
        val fixture = Fixture()
        val body = dataSerializer.encodeToByteArray(
            BusinessServerError.serializer(),
            BusinessServerError(errorCode = 200027, message = "Forbidden"),
        )
        val dataSource = fixture.dataSourceAnswering(HttpStatusCode.Forbidden, body)

        whenn()
        val result = runCatching { dataSource.createAppointment(fixture.draft) }.exceptionOrNull()

        then()
        assertIs<Error.BusinessError>(result)
        assertFalse(result is BookingError)
        assertEquals(200027, result.errorCode)
    }
}
