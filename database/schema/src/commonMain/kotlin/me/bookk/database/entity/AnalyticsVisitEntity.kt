package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

@Entity(
    tableName = "analytics_visit",
    indices = [Index("businessId", "day")],
)
class AnalyticsVisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val businessId: Uuid,
    val clientId: Uuid,
    val day: LocalDate,
    val employeeId: Uuid,
    val status: String,
    val currency: String,
    val finalPrice: Long,
    val hasAccount: Boolean,
)
