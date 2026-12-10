package me.bookk.database.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.Index
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_day",
    primaryKeys = ["businessId", "employeeId", "day"],
    indices = [Index("businessId", "day")],
)
class AnalyticsDayEntity(
    val businessId: Uuid,
    val employeeId: Uuid,
    val day: LocalDate,
    val completed: Int,
    val cancelled: Int,
    val noShow: Int,
    val unresolved: Int,
    val scheduled: Int,
    val currency: String,
    val earned: Long,
    val lost: Long,
    val scheduledValue: Long,
    val upsellValue: Long,
    val upsellVisits: Int,
    val bookedMinutes: Int,
    val onlineCount: Int,
    val lastMinuteCancellations: Int,
    @Embedded(prefix = "fromNow_") val fromNow: AnalyticsFromNowColumns?,
    @Embedded(prefix = "requests_") val requests: AnalyticsRequestColumns?,
)

class AnalyticsFromNowColumns(
    val bookedMinutes: Int,
    val scheduledValue: Long,
    val scheduled: Int,
)

class AnalyticsRequestColumns(
    val created: Int,
    val expired: Int,
)
