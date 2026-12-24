package me.bookk.feature.appointments.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class AppointmentRequestUpdateRemote(
    @ProtoNumber(1) val id: Uuid,
    @ProtoNumber(2) val date: Instant,
    @ProtoNumber(3) val employeeId: Uuid,
    @ProtoNumber(4) val services: List<RequestedServiceRemote>,
)
