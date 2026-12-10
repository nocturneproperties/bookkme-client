package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.ForeignKey.Companion.CASCADE
import androidx.room3.Index
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_day_bucket",
    primaryKeys = ["businessId", "employeeId", "day", "kind", "start"],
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
class AnalyticsDayBucketEntity(
    val businessId: Uuid,
    val employeeId: Uuid,
    val day: LocalDate,
    val kind: AnalyticsBucketKind,
    val start: Int,
    val count: Int,
)

enum class AnalyticsBucketKind {
    LEAD_TIME_DAYS,
    COMPLETED_BY_HOUR,
}
