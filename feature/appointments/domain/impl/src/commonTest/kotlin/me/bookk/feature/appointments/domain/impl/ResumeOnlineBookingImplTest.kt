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
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.datasource.AppointmentSettingsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class ResumeOnlineBookingImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private val businessId = Uuid.random()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        businessId: Uuid,
    ) {
        val dataSource = mock<AppointmentSettingsDataSource>()
        val sut = ResumeOnlineBookingImpl(dataSource)

        val paused = AppointmentSettings.stub(businessId).copy(
            onlineBookingPaused = true,
            appointmentNote = "Changed on another phone",
        )
        val resumed = paused.copy(onlineBookingPaused = false)

        fun stubFetched(settings: AppointmentSettings) {
            everySuspend { dataSource.getAppointmentSettings(settings.businessId) } returns settings
        }

        fun stubUpdateAndSave() {
            everySuspend { dataSource.updateAppointmentSettings(any()) } returns resumed
            everySuspend { dataSource.saveAppointmentSettingsInDB(any()) } returns Unit
        }
    }

    @Test
    fun `turns online booking back on in the settings fetched from the backend`() = runUnitTest {
        given()
        val fixture = Fixture(businessId)
        fixture.stubFetched(fixture.paused)
        fixture.stubUpdateAndSave()

        whenn()
        fixture.sut(businessId)

        then()
        verifySuspend { fixture.dataSource.updateAppointmentSettings(fixture.resumed) }
    }

    @Test
    fun `saves the resumed settings`() = runUnitTest {
        given()
        val fixture = Fixture(businessId)
        fixture.stubFetched(fixture.paused)
        fixture.stubUpdateAndSave()

        whenn()
        fixture.sut(businessId)

        then()
        verifySuspend { fixture.dataSource.saveAppointmentSettingsInDB(fixture.resumed) }
    }

    @Test
    fun `only saves the fetched settings when online booking is already on`() = runUnitTest {
        given()
        val fixture = Fixture(businessId)
        fixture.stubFetched(fixture.resumed)
        fixture.stubUpdateAndSave()

        whenn()
        fixture.sut(businessId)

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.updateAppointmentSettings(any()) }
        verifySuspend { fixture.dataSource.saveAppointmentSettingsInDB(fixture.resumed) }
    }

    @Test
    fun `saves nothing when the update fails`() = runUnitTest {
        given()
        val fixture = Fixture(businessId)
        fixture.stubFetched(fixture.paused)
        everySuspend { fixture.dataSource.updateAppointmentSettings(any()) } throws
            IllegalStateException()

        whenn()
        assertFailsWith<IllegalStateException> { fixture.sut(businessId) }

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveAppointmentSettingsInDB(any()) }
    }
}
