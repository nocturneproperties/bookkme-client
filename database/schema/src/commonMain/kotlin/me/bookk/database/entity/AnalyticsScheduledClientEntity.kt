package me.bookk.database.entity

import androidx.room3.Entity
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_scheduled_client",
    primaryKeys = ["businessId", "clientId"],
)
class AnalyticsScheduledClientEntity(
    val businessId: Uuid,
    val clientId: Uuid,
)
