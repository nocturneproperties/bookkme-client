package me.bookk.feature.appointments.data.remote.model

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.domain.entity.BookingReference
import me.bookk.feature.appointments.domain.api.entity.Appointment
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class AppointmentRemote(
    @ProtoNumber(1) val id: Uuid,
    @ProtoNumber(2) val initiatorUserId: Uuid,
    @ProtoNumber(3) val businessId: Uuid,
    @ProtoNumber(4) val employee: EmployeeSnapshotRemote,
    @ProtoNumber(5) val client: ClientSnapshotRemote,
    @ProtoNumber(6) val services: List<ServiceSnapshotRemote>,
    @ProtoNumber(7) val status: AppointmentStatusRemote,
    @ProtoNumber(8) val date: Instant,
    @ProtoNumber(9) val note: String,
    @ProtoNumber(10) val cancellationReason: String,
    @ProtoNumber(11) val completedBy: AppointmentCompletedByRemote? = null,
    @ProtoNumber(12) val priceAdjustment: PriceAdjustmentRemote? = null,
    @ProtoNumber(13) val clientNote: String = "",
    @ProtoNumber(14) val businessName: String = "",
    @ProtoNumber(18) val reference: Int = 0,
) {
    fun toDomain(): Appointment {
        return Appointment(
            id = id,
            userId = initiatorUserId,
            businessId = businessId,
            employee = employee.toDomain(),
            client = client.toDomain(),
            services = services.map { it.toDomain() },
            status = status.toDomain(),
            date = date.toLocalDateTime(TimeZone.currentSystemDefault()),
            note = note,
            cancellationReason = cancellationReason,
            completedBy = completedBy?.toDomain(),
            priceAdjustment = priceAdjustment?.toDomain(),
            clientNote = clientNote,
            businessName = businessName,
            reference = BookingReference.fromWire(reference),
        )
    }
}
