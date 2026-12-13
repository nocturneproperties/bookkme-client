package me.bookk.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.uuid.Uuid

@Entity(
    tableName = "notification_settings",
    indices = [Index("userId", unique = true)],
)
class NotificationSettingsEntity(
    @PrimaryKey
    val id: Uuid,
    val userId: Uuid,
    val personalAppointments: Boolean,
    @ColumnInfo(defaultValue = "1") val personalReminders: Boolean,
    @ColumnInfo(defaultValue = "1") val businessAppointments: Boolean,
    @ColumnInfo(defaultValue = "0") val businessReminders: Boolean,
    @ColumnInfo(defaultValue = "0") val businessSchedule: Boolean,
)
