package me.bookk.feature.appointments.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.dao.AppointmentDao
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryFilter
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.uuid.Uuid

class AppointmentHistoryCacheTest {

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
        val appointmentDao = mock<AppointmentDao> {
            every {
                observeHistory(any(), any(), any(), any(), any(), any(), any())
            } returns flowOf(emptyList())
        }
        private val provider = mock<PreferenceProvider> {
            every { get(any()) } returns mock<Preferences>()
        }
        private val client = HttpClient(MockEngine { respondError(HttpStatusCode.NotFound) })
        val sut = CommonAppointmentDataSource(client, appointmentDao, provider)
    }

    @Test
    fun `observes every cached appointment of the business without a filter`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.observeAppointmentHistoryInDb(fixture.businessId, AppointmentHistoryFilter())
            .first()

        then()
        verify {
            fixture.appointmentDao.observeHistory(
                businessId = fixture.businessId,
                anyStatus = true,
                statuses = emptyList(),
                clientId = null,
                employeeId = null,
                from = null,
                until = null,
            )
        }
    }

    @Test
    fun `observes the cached appointments matching the filter`() = runUnitTest {
        given()
        val fixture = Fixture()
        val clientId = Uuid.random()
        val employeeId = Uuid.random()
        val filter = AppointmentHistoryFilter(
            statuses = setOf(AppointmentStatus.COMPLETED, AppointmentStatus.NO_SHOW),
            clientId = clientId,
            employeeId = employeeId,
        )

        whenn()
        fixture.sut.observeAppointmentHistoryInDb(fixture.businessId, filter).first()

        then()
        verify {
            fixture.appointmentDao.observeHistory(
                businessId = fixture.businessId,
                anyStatus = false,
                statuses = listOf("COMPLETED", "NO_SHOW"),
                clientId = clientId,
                employeeId = employeeId,
                from = null,
                until = null,
            )
        }
    }

    @Test
    fun `observes the period from the start of its first day until the start of the day after its last`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val timeZone = TimeZone.currentSystemDefault()
            val filter = AppointmentHistoryFilter(
                from = LocalDate(2026, 11, 10),
                to = LocalDate(2026, 11, 20),
            )

            whenn()
            fixture.sut.observeAppointmentHistoryInDb(fixture.businessId, filter).first()

            then()
            verify {
                fixture.appointmentDao.observeHistory(
                    businessId = fixture.businessId,
                    anyStatus = true,
                    statuses = emptyList(),
                    clientId = null,
                    employeeId = null,
                    from = LocalDate(2026, 11, 10).atStartOfDayIn(timeZone),
                    until = LocalDate(2026, 11, 21).atStartOfDayIn(timeZone),
                )
            }
        }
}
