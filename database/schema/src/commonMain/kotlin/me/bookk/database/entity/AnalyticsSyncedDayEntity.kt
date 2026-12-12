package me.bookk.database.entity

import androidx.room3.Entity
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_synced_day",
    primaryKeys = ["businessId", "day"],
)
class AnalyticsSyncedDayEntity(
    val businessId: Uuid,
    val day: LocalDate,
    val fetchedAt: Instant,
    val hasRequestData: Boolean,
)
