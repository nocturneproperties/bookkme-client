package me.bookk.database.entity

import androidx.room3.Entity
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_client_name",
    primaryKeys = ["businessId", "clientId"],
)
class AnalyticsClientNameEntity(
    val businessId: Uuid,
    val clientId: Uuid,
    val name: String?,
    val lastName: String?,
)
