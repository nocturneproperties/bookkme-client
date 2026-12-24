package me.bookk.feature.appointments.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.dao.AppointmentRequestDao
import me.bookk.feature.appointments.data.mapping.toUpdateRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestStatusRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestUpdateRemote
import me.bookk.feature.appointments.data.remote.model.ClientSnapshotRemote
import me.bookk.feature.appointments.data.remote.model.EmployeeSnapshotRemote
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestStatus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentRequestDetailsHttpTest {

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
        val request = AppointmentRequest.stub(date = Instant.parse("2026-12-24T09:30:00Z"))
        var sent: HttpRequestData? = null
        var sentBody = ByteArray(0)
        var status = HttpStatusCode.OK
        var contentType = ContentType.Application.ProtoBuf
        var body = dataSerializer.encodeToByteArray(
            AppointmentRequestRemote.serializer(),
            request.answered(),
        )
        val client = HttpClient(
            MockEngine {
                sent = it
                sentBody = it.body.toByteArray()
                respond(body, status, headersOf(HttpHeaders.ContentType, contentType.toString()))
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        private val provider = mock<PreferenceProvider> {
            every { get(any()) } returns mock<Preferences>()
        }
        val sut =
            CommonAppointmentRequestDataSource(client, mock<AppointmentRequestDao>(), provider)

        suspend fun <T> call(action: suspend CommonAppointmentRequestDataSource.() -> T): T {
            return try {
                sut.action()
            } finally {
                client.close()
            }
        }

        private fun AppointmentRequest.answered(): AppointmentRequestRemote {
            return AppointmentRequestRemote(
                id = id,
                initiatorUserId = userId,
                businessId = businessId,
                employee = EmployeeSnapshotRemote(employee.id, employee.userId, employee.fullName),
                client = ClientSnapshotRemote(
                    client.id,
                    client.fullName,
                    client.phone,
                    client.email,
                ),
                services = emptyList(),
                status = AppointmentRequestStatusRemote.PENDING,
                date = date,
                note = note,
                declineReason = declineReason,
            )
        }
    }

    @Test
    fun `fetches one request by its id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.call { getAppointmentRequestFromRemote(fixture.request.id) }

        then()
        assertEquals(HttpMethod.Get, fixture.sent?.method)
        assertEquals(
            "/api/appointments/request/${fixture.request.id}",
            fixture.sent?.url?.encodedPath,
        )
        assertEquals(fixture.request.id, result.id)
        assertEquals(AppointmentRequestStatus.PENDING, result.status)
    }

    @Test
    fun `maps the plain text answer of a missing request to not found`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.status = HttpStatusCode.NotFound
        fixture.contentType = ContentType.Text.Plain
        fixture.body = "Not found".encodeToByteArray()

        whenn()
        val result = runCatching {
            fixture.call { getAppointmentRequestFromRemote(fixture.request.id) }
        }

        then()
        assertFailsWith<DomainError.NotFound> { result.getOrThrow() }
    }

    @Test
    fun `puts the edited request and returns the server result`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.call { updateAppointmentRequest(fixture.request) }

        then()
        assertEquals(HttpMethod.Put, fixture.sent?.method)
        assertEquals(
            "/api/appointments/request/${fixture.request.id}",
            fixture.sent?.url?.encodedPath,
        )
        assertEquals(
            fixture.request.toUpdateRemote(),
            dataSerializer.decodeFromByteArray(
                AppointmentRequestUpdateRemote.serializer(),
                fixture.sentBody,
            ),
        )
        assertEquals(fixture.request.id, result.id)
    }
}
