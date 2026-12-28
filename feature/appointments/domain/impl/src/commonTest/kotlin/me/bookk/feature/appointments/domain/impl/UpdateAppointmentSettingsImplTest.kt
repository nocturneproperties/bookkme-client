package me.bookk.feature.appointments.domain.impl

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
import me.bookk.feature.appointments.domain.api.UpdateAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentErrorCodes
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.ReminderOffset
import me.bookk.feature.appointments.domain.datasource.AppointmentSettingsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateAppointmentSettingsImplTest {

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
        val dataSource = mock<AppointmentSettingsDataSource>()
        val sut = UpdateAppointmentSettingsImpl(dataSource)
    }

    @Test
    fun `returns updated settings`() = runUnitTest {
        given()
        val fixture = Fixture()
        val settings = AppointmentSettings.stub()
        val updated = AppointmentSettings.stub()
        everySuspend { fixture.dataSource.updateAppointmentSettings(settings) } returns updated
        everySuspend { fixture.dataSource.saveAppointmentSettingsInDB(updated) } returns Unit

        whenn()
        val result = fixture.sut(settings)

        then()
        assertEquals(updated, result)
    }

    @Test
    fun `saves updated settings in DB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val settings = AppointmentSettings.stub()
        val updated = AppointmentSettings.stub()
        everySuspend { fixture.dataSource.updateAppointmentSettings(settings) } returns updated
        everySuspend { fixture.dataSource.saveAppointmentSettingsInDB(updated) } returns Unit

        whenn()
        fixture.sut(settings)

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.dataSource.saveAppointmentSettingsInDB(updated)
        }
    }

    @Test
    fun `sends trimmed appointment note to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val settings = AppointmentSettings.stub().copy(appointmentNote = "  Please arrive early \n")
        val trimmed = settings.copy(appointmentNote = "Please arrive early")
        everySuspend { fixture.dataSource.updateAppointmentSettings(trimmed) } returns trimmed
        everySuspend { fixture.dataSource.saveAppointmentSettingsInDB(trimmed) } returns Unit

        whenn()
        fixture.sut(settings)

        then()
        verifySuspend { fixture.dataSource.updateAppointmentSettings(trimmed) }
    }

    @Test
    fun `sends the chosen client reminders to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val reminders = listOf(ReminderOffset.ONE_HOUR, ReminderOffset.TWO_DAYS)
        val settings = AppointmentSettings.stub().copy(clientReminders = reminders)
        everySuspend { fixture.dataSource.updateAppointmentSettings(settings) } returns settings
        everySuspend { fixture.dataSource.saveAppointmentSettingsInDB(settings) } returns Unit

        whenn()
        fixture.sut(settings)

        then()
        verifySuspend { fixture.dataSource.updateAppointmentSettings(settings) }
    }

    @Test
    fun `sends the online booking pause to backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        val settings = AppointmentSettings.stub().copy(onlineBookingPaused = true)
        everySuspend { fixture.dataSource.updateAppointmentSettings(settings) } returns settings
        everySuspend { fixture.dataSource.saveAppointmentSettingsInDB(settings) } returns Unit

        whenn()
        fixture.sut(settings)

        then()
        verifySuspend { fixture.dataSource.updateAppointmentSettings(settings) }
    }

    @Test
    fun `throws ClientRemindersInvalid when backend rejects the client reminders`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateAppointmentSettings(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.CLIENT_REMINDERS_INVALID, "msg")

        whenn()
        val error = assertFailsWith<Throwable> { fixture.sut(AppointmentSettings.stub()) }

        then()
        assertIs<UpdateAppointmentSettings.Error.ClientRemindersInvalid>(error)
    }

    @Test
    fun `does not save settings when backend rejects the client reminders`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateAppointmentSettings(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.CLIENT_REMINDERS_INVALID, "msg")

        whenn()
        runCatching { fixture.sut(AppointmentSettings.stub()) }

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveAppointmentSettingsInDB(any()) }
    }

    @Test
    fun `throws MinBookingNoticeInvalid when backend rejects the notice`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateAppointmentSettings(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.MIN_BOOKING_NOTICE_INVALID, "msg")

        whenn()
        val error = assertFailsWith<Throwable> { fixture.sut(AppointmentSettings.stub()) }

        then()
        assertIs<UpdateAppointmentSettings.Error.MinBookingNoticeInvalid>(error)
    }

    @Test
    fun `does not save settings when backend rejects the notice`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateAppointmentSettings(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.MIN_BOOKING_NOTICE_INVALID, "msg")

        whenn()
        runCatching { fixture.sut(AppointmentSettings.stub()) }

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveAppointmentSettingsInDB(any()) }
    }

    @Test
    fun `rethrows other backend errors unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.updateAppointmentSettings(any()) } throws
            DomainError.BusinessError(AppointmentErrorCodes.SLOT_RANGE_INVALID, "msg")

        whenn()
        val error = assertFailsWith<Throwable> { fixture.sut(AppointmentSettings.stub()) }

        then()
        assertIs<DomainError.BusinessError>(error)
    }
}
