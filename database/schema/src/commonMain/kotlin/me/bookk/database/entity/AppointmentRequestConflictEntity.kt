package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.Index
import kotlin.uuid.Uuid

@Entity(
    tableName = "appointment_request_conflict",
    primaryKeys = ["requestId", "appointmentId"],
    indices = [Index("businessId"), Index("appointmentId")],
)
class AppointmentRequestConflictEntity(
    val requestId: Uuid,
    val appointmentId: Uuid,
    val businessId: Uuid,
)
