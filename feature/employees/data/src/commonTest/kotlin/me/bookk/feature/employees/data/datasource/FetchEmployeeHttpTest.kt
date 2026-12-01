package me.bookk.feature.employees.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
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
import me.bookk.database.dao.EmployeeDao
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.data.remote.model.BusinessPermissionsRemote
import me.bookk.feature.employees.data.remote.model.EmployeeRemote
import me.bookk.feature.employees.data.remote.model.ResourcePermissionRemote
import me.bookk.feature.employees.data.remote.model.ScheduleRemote
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class FetchEmployeeHttpTest {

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
        val businessId = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val id = Uuid.parse("00000000-0000-0000-0000-000000000002")
        var request: HttpRequestData? = null
        val client = HttpClient(
            MockEngine {
                request = it
                respond(
                    dataSerializer.encodeToByteArray(EmployeeRemote.serializer(), remote()),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
        }
        val preferenceProvider = mock<PreferenceProvider> {
            every { get(any()) } returns mock<Preferences>()
        }
        val sut = EmployeeDataSourceImpl(client, mock<EmployeeDao>(), preferenceProvider)

        private fun remote(): EmployeeRemote {
            val viewOnly = ResourcePermissionRemote.fromDomain(
                ResourcePermission(view = true, update = false, delete = false),
            )
            return EmployeeRemote(
                id = id,
                businessId = businessId,
                name = "Andrii",
                lastName = "Koval",
                phone = null,
                email = null,
                userId = Uuid.random(),
                services = emptyList(),
                schedule = ScheduleRemote.fromDomain(WorkingSchedule()),
                createdAt = Instant.fromEpochMilliseconds(0),
                permissions = BusinessPermissionsRemote(
                    business = viewOnly,
                    employees = viewOnly,
                    clients = viewOnly,
                    services = viewOnly,
                    appointments = viewOnly,
                ),
                label = "Senior stylist",
            )
        }
    }

    @Test
    fun `gets the employee from its route`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.fetchEmployee(fixture.businessId, fixture.id)

        then()
        assertEquals(HttpMethod.Get, fixture.request?.method)
        assertEquals(
            "/api/business/${fixture.businessId}/employee/${fixture.id}",
            fixture.request?.url?.encodedPath,
        )
    }

    @Test
    fun `returns the employee`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.fetchEmployee(fixture.businessId, fixture.id)

        then()
        assertEquals(fixture.id, result.id)
        assertEquals("Andrii Koval", result.fullName)
        assertEquals("Senior stylist", result.label)
    }
}
