package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.ForeignKey.Companion.CASCADE
import androidx.room3.Index
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_day_service",
    primaryKeys = ["businessId", "employeeId", "day", "serviceId"],
    foreignKeys = [
        ForeignKey(
            entity = AnalyticsDayEntity::class,
            parentColumns = ["businessId", "employeeId", "day"],
            childColumns = ["businessId", "employeeId", "day"],
            onDelete = CASCADE,
        ),
    ],
    indices = [Index("businessId", "employeeId", "day")],
)
class AnalyticsDayServiceEntity(
    val businessId: Uuid,
    val employeeId: Uuid,
    val day: LocalDate,
    val serviceId: Uuid,
    val completed: Int,
    val revenue: Long,
)
