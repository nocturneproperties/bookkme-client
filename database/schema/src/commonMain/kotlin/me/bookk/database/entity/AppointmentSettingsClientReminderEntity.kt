package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.ForeignKey.Companion.CASCADE
import androidx.room3.Index
import kotlin.uuid.Uuid

@Entity(
    tableName = "appointment_settings_client_reminder",
    primaryKeys = ["settingsId", "offset"],
    foreignKeys = [
        ForeignKey(
            entity = AppointmentSettingsEntity::class,
            parentColumns = ["id"],
            childColumns = ["settingsId"],
            onDelete = CASCADE,
        ),
    ],
    indices = [Index("settingsId")],
)
class AppointmentSettingsClientReminderEntity(
    val settingsId: Uuid,
    val offset: String,
)
