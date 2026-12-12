package me.bookk.database.entity

import androidx.room3.Entity
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_client_counts",
    primaryKeys = ["businessId", "periodStart", "periodEnd"],
)
class AnalyticsClientCountsEntity(
    val businessId: Uuid,
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val newOnline: Int,
    val newByTeam: Int,
    val withAccount: Int,
    val withoutAccount: Int,
    val fetchedAt: Instant,
)
