package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity(tableName = "analytics_visit_sync")
class AnalyticsVisitSyncEntity(
    @PrimaryKey val businessId: Uuid,
    val syncToken: String,
    val fetchedAt: Instant,
)
