package me.bookk.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.ForeignKey.Companion.CASCADE
import androidx.room3.PrimaryKey
import kotlin.uuid.Uuid

@Entity(
    tableName = "business_logo",
    foreignKeys = [
        ForeignKey(
            entity = BusinessEntity::class,
            parentColumns = ["id"],
            childColumns = ["businessId"],
            onDelete = CASCADE,
        ),
    ],
)
class BusinessLogoEntity(
    @PrimaryKey val businessId: Uuid,
    val version: String,
    val image: ByteArray,
)
