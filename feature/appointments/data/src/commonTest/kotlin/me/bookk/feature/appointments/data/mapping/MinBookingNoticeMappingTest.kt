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
import me.bookk.feature.appointments.data.remote.model.AppointmentSettingsUpdateRemote
import me.bookk.feature.appointments.data.remote.model.BookingInfoRemote
import me.bookk.feature.appointments.data.remote.model.ClientRemindersRemote
import me.bookk.feature.appointments.data.remote.model.ResourcePermissionRemote
import me.bookk.feature.appointments.data.remote.model.WorkingScheduleRemote
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.BookingInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class MinBookingNoticeMappingTest {

    private val withNotice = AppointmentSettings.stub().copy(minBookingNoticeMinutes = 120)

    private fun AppointmentSettings.toLocal() = AppointmentSettingsLocal(
        entity = toEntity(),
        daySchedules = toDayScheduleEntities(),
        workHours = toWorkHourEntities(),
        dayOffs = toDayOffEntities(),
        clientReminders = toClientReminderEntities(),
    )

    private val remoteSettings = AppointmentSettingsRemote(
        id = Uuid.random(),
        businessId = Uuid.random(),
        timeZone = TimeZone.UTC,
        schedule = WorkingScheduleRemote(days = emptyMap(), dayOffs = emptyList()),
        automaticApproval = false,
        inBetweenBreakInMinutes = 10,
        appointmentNote = "",
        permissions = ResourcePermissionRemote(),
        clientReminders = ClientRemindersRemote(emptyList()),
    )

    @Serializable
    private class BookingInfoWithoutNoticeRemote(
        @ProtoNumber(1) val businessId: Uuid,
        @ProtoNumber(2) val appointmentNote: String,
    )

    @Test
    fun `fetched settings carry the notice`() = runUnitTest {
        given()
        val remote = remoteSettings.copy(minBookingNoticeMinutes = 120)

        whenn()
        val settings = remote.toDomain()

        then()
        assertEquals(120, settings.minBookingNoticeMinutes)
    }

    @Test
    fun `fetched settings without a notice read as no notice`() = runUnitTest {
        given()
        val remote = remoteSettings

        whenn()
        val settings = remote.toDomain()

        then()
        assertEquals(0, settings.minBookingNoticeMinutes)
    }

    @Test
    fun `settings update carries the notice`() = runUnitTest {
        given()
        val settings = withNotice

        whenn()
        val update = settings.toRemote()

        then()
        assertEquals(120, update.minBookingNoticeMinutes)
    }

    @Test
    fun `settings update sends no notice as zero instead of leaving it out`() = runUnitTest {
        given()
        val update = withNotice.copy(minBookingNoticeMinutes = 0).toRemote()
        val serializer = AppointmentSettingsUpdateRemote.serializer()

        whenn()
        val sent = dataSerializer.encodeToByteArray(serializer, update)

        then()
        val leftOut = update.copy(minBookingNoticeMinutes = null)
        val withoutNotice = dataSerializer.encodeToByteArray(serializer, leftOut)
        assertEquals(byteArrayOf((9 shl 3).toByte(), 0).toList(), sent.drop(withoutNotice.size))
    }

    @Test
    fun `stored settings keep the notice`() = runUnitTest {
        given()
        val settings = withNotice

        whenn()
        val restored = settings.toLocal().toDomain()

        then()
        assertEquals(120, restored.minBookingNoticeMinutes)
    }

    @Test
    fun `fetched booking info carries the notice`() = runUnitTest {
        given()
        val remote = BookingInfoRemote(businessId = Uuid.random(), minBookingNoticeMinutes = 120)

        whenn()
        val info = remote.toDomain()

        then()
        assertEquals(120, info.minBookingNoticeMinutes)
    }

    @Test
    fun `booking info without a notice reads as no notice`() = runUnitTest {
        given()
        val bytes = dataSerializer.encodeToByteArray(
            BookingInfoWithoutNoticeRemote.serializer(),
            BookingInfoWithoutNoticeRemote(Uuid.random(), "Come early"),
        )

        whenn()
        val info = dataSerializer.decodeFromByteArray(BookingInfoRemote.serializer(), bytes)

        then()
        assertEquals(0, info.toDomain().minBookingNoticeMinutes)
    }

    @Test
    fun `stored booking info keeps the notice`() = runUnitTest {
        given()
        val info = BookingInfo(
            businessId = Uuid.random(),
            appointmentNote = "",
            onlineBookingPaused = false,
            maxBookingDaysAhead = 730,
            minBookingNoticeMinutes = 120,
        )

        whenn()
        val restored = info.toEntity().toDomain()

        then()
        assertEquals(info, restored)
    }
}
