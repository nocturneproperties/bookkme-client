package me.bookk.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.uuid.Uuid

@Entity(tableName = "booking_info")
data class BookingInfoEntity(
    @PrimaryKey val businessId: Uuid,
    val appointmentNote: String,
    @ColumnInfo(defaultValue = "0") val onlineBookingPaused: Boolean = false,
    @ColumnInfo(defaultValue = "730") val maxBookingDaysAhead: Int = 730,
    @ColumnInfo(defaultValue = "0") val minBookingNoticeMinutes: Int = 0,
)
