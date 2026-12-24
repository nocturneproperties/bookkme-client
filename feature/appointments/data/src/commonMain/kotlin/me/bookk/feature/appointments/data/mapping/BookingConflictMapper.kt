package me.bookk.feature.appointments.data.mapping

import me.bookk.database.entity.AppointmentRequestConflictEntity
import me.bookk.database.relation.AppointmentRequestConflictLocal
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest

internal fun AppointmentRequest.toConflictEntities(): List<AppointmentRequestConflictEntity> {
    return conflicts.map {
        AppointmentRequestConflictEntity(
            requestId = id,
            appointmentId = it.id,
            businessId = businessId,
        )
    }
}

internal fun List<AppointmentRequestConflictLocal>.toAppointments(): List<Appointment> {
    return mapNotNull { it.appointment?.toDomain() }.sortedBy { it.date }
}
