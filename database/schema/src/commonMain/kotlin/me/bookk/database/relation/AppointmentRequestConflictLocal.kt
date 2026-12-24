package me.bookk.database.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import me.bookk.database.entity.AppointmentEntity
import me.bookk.database.entity.AppointmentRequestConflictEntity

class AppointmentRequestConflictLocal(
    @Embedded val entity: AppointmentRequestConflictEntity,
    @Relation(
        entity = AppointmentEntity::class,
        parentColumns = ["appointmentId"],
        entityColumns = ["id"],
    )
    val appointment: AppointmentLocal?,
)
