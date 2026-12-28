package me.bookk.feature.appointments.data.mapping

import kotlinx.datetime.TimeZone
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.relation.AppointmentSettingsLocal
import me.bookk.feature.appointments.data.remote.model.AppointmentSettingsRemote
import me.bookk.feature.appointments.data.remote.model.BookingInfoRemote
import me.bookk.feature.appointments.data.remote.model.ClientRemindersRemote
import me.bookk.feature.appointments.data.remote.model.ResourcePermissionRemote
import me.bookk.feature.appointments.data.remote.model.WorkingScheduleRemote
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.BookingInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class BookingHorizonMappingTest {

    private val limited = AppointmentSettings.stub().copy(maxBookingDaysAhead = 60)

    private fun AppointmentSettings.toLocal() = AppointmentSettingsLocal(
        entity = toEntity(),
        daySchedules = toDayScheduleEntities(),
        workHours = toWorkHourEntities(),
        dayOffs = toDayOffEntities(),
        clientReminders = toClientReminderEntities(),
    )

    private fun remoteSettings(maxBookingDaysAhead: Int) = AppointmentSettingsRemote(
        id = Uuid.random(),
        businessId = Uuid.random(),
        timeZone = TimeZone.UTC,
        schedule = WorkingScheduleRemote(days = emptyMap(), dayOffs = emptyList()),
        automaticApproval = false,
        inBetweenBreakInMinutes = 10,
        appointmentNote = "",
        permissions = ResourcePermissionRemote(),
        clientReminders = ClientRemindersRemote(emptyList()),
        maxBookingDaysAhead = maxBookingDaysAhead,
    )

    @Serializable
    private class BookingInfoWithoutLimitRemote(
        @ProtoNumber(1) val businessId: Uuid,
        @ProtoNumber(2) val appointmentNote: String,
    )

    @Test
    fun `fetched settings carry the booking limit`() = runUnitTest {
        given()
        val remote = remoteSettings(maxBookingDaysAhead = 60)

        whenn()
        val settings = remote.toDomain()

        then()
        assertEquals(60, settings.maxBookingDaysAhead)
    }

    @Test
    fun `settings update carries the booking limit`() = runUnitTest {
        given()
        val settings = limited

        whenn()
        val update = settings.toRemote()

        then()
        assertEquals(60, update.maxBookingDaysAhead)
    }

    @Test
    fun `stored settings keep the booking limit`() = runUnitTest {
        given()
        val settings = limited

        whenn()
        val restored = settings.toLocal().toDomain()

        then()
        assertEquals(60, restored.maxBookingDaysAhead)
    }

    @Test
    fun `fetched booking info carries the booking limit`() = runUnitTest {
        given()
        val remote = BookingInfoRemote(businessId = Uuid.random(), maxBookingDaysAhead = 60)

        whenn()
        val info = remote.toDomain()

        then()
        assertEquals(60, info.maxBookingDaysAhead)
    }

    @Test
    fun `booking info without a booking limit reads as two years`() = runUnitTest {
        given()
        val bytes = dataSerializer.encodeToByteArray(
            BookingInfoWithoutLimitRemote.serializer(),
            BookingInfoWithoutLimitRemote(Uuid.random(), "Come early"),
        )

        whenn()
        val info = dataSerializer.decodeFromByteArray(BookingInfoRemote.serializer(), bytes)

        then()
        assertEquals(730, info.toDomain().maxBookingDaysAhead)
    }

    @Test
    fun `stored booking info keeps the booking limit`() = runUnitTest {
        given()
        val info = BookingInfo(
            businessId = Uuid.random(),
            appointmentNote = "",
            onlineBookingPaused = false,
            maxBookingDaysAhead = 60,
            minBookingNoticeMinutes = 0,
        )

        whenn()
        val restored = info.toEntity().toDomain()

        then()
        assertEquals(info, restored)
    }
}
