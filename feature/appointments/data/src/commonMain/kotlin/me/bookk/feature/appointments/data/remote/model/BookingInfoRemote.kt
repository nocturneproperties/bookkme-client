package me.bookk.feature.appointments.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.BookingInfo
import kotlin.uuid.Uuid

@Serializable
data class BookingInfoRemote(
    @ProtoNumber(1) val businessId: Uuid,
    @ProtoNumber(2) val appointmentNote: String = "",
    @ProtoNumber(3) val onlineBookingPaused: Boolean = false,
    @ProtoNumber(4) val maxBookingDaysAhead: Int = AppointmentSettings.MAX_BOOKING_DAYS_AHEAD,
    @ProtoNumber(5) val minBookingNoticeMinutes: Int = 0,
) {
    fun toDomain(): BookingInfo {
        return BookingInfo(
            businessId = businessId,
            appointmentNote = appointmentNote,
            onlineBookingPaused = onlineBookingPaused,
            maxBookingDaysAhead = maxBookingDaysAhead,
            minBookingNoticeMinutes = minBookingNoticeMinutes,
        )
    }
}
