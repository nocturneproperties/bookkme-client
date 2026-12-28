package me.bookk.feature.appointments.data.mapping

import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.relation.AppointmentSettingsLocal
import me.bookk.feature.appointments.data.remote.model.AppointmentSettingsRemote
import me.bookk.feature.appointments.data.remote.model.ClientRemindersRemote
import me.bookk.feature.appointments.data.remote.model.ResourcePermissionRemote
import me.bookk.feature.appointments.data.remote.model.WorkingScheduleRemote
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.BookingInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class OnlineBookingPauseMappingTest {

    private val paused = AppointmentSettings.stub().copy(onlineBookingPaused = true)

    private fun AppointmentSettings.toLocal() = AppointmentSettingsLocal(
        entity = toEntity(),
        daySchedules = toDayScheduleEntities(),
        workHours = toWorkHourEntities(),
        dayOffs = toDayOffEntities(),
        clientReminders = toClientReminderEntities(),
    )

    private fun remoteSettings(onlineBookingPaused: Boolean) = AppointmentSettingsRemote(
        id = Uuid.random(),
        businessId = Uuid.random(),
        timeZone = TimeZone.UTC,
        schedule = WorkingScheduleRemote(days = emptyMap(), dayOffs = emptyList()),
        automaticApproval = false,
        inBetweenBreakInMinutes = 10,
        appointmentNote = "",
        permissions = ResourcePermissionRemote(),
        clientReminders = ClientRemindersRemote(emptyList()),
        onlineBookingPaused = onlineBookingPaused,
    )

    @Test
    fun `fetched settings carry the online booking pause`() = runUnitTest {
        given()
        val remote = remoteSettings(onlineBookingPaused = true)

        whenn()
        val settings = remote.toDomain()

        then()
        assertTrue(settings.onlineBookingPaused)
    }

    @Test
    fun `settings update carries the online booking pause`() = runUnitTest {
        given()
        val settings = paused

        whenn()
        val update = settings.toRemote()

        then()
        assertEquals(true, update.onlineBookingPaused)
    }

    @Test
    fun `stored settings keep the online booking pause`() = runUnitTest {
        given()
        val settings = paused

        whenn()
        val restored = settings.toLocal().toDomain()

        then()
        assertTrue(restored.onlineBookingPaused)
    }

    @Test
    fun `stored booking info keeps the online booking pause`() = runUnitTest {
        given()
        val info =
            BookingInfo(
                Uuid.random(),
                "",
                onlineBookingPaused = true,
                maxBookingDaysAhead = 730,
                minBookingNoticeMinutes = 0,
            )

        whenn()
        val restored = info.toEntity().toDomain()

        then()
        assertEquals(info, restored)
    }
}
