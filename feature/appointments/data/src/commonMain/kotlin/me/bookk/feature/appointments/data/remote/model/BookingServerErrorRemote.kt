package me.bookk.feature.appointments.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.appointments.domain.api.entity.BookingError
import kotlin.time.Instant

@Serializable
data class BookingServerErrorRemote(
    @ProtoNumber(1) val errorCode: Int,
    @ProtoNumber(2) val message: String,
    @ProtoNumber(3) val conflicts: List<TimeSlotRemote> = emptyList(),
    @ProtoNumber(4) val breakMinutes: Int? = null,
    @ProtoNumber(5) val workingHours: List<WorkHourRemote> = emptyList(),
) {
    fun toDomain(): BookingError {
        return BookingError(
            errorCode = errorCode,
            message = message,
            workingHours = workingHours.map { it.toDomain() },
        )
    }
}

@Serializable
data class TimeSlotRemote(
    @ProtoNumber(1) val start: Instant,
    @ProtoNumber(2) val end: Instant,
)
