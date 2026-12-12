package me.bookk.database.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import me.bookk.database.entity.AnalyticsDayBucketEntity
import me.bookk.database.entity.AnalyticsDayEntity
import me.bookk.database.entity.AnalyticsDayServiceEntity

class AnalyticsDayLocal(
    @Embedded val entity: AnalyticsDayEntity,
    @Relation(
        parentColumns = ["businessId", "employeeId", "day"],
        entityColumns = ["businessId", "employeeId", "day"],
    )
    val buckets: List<AnalyticsDayBucketEntity>,
    @Relation(
        parentColumns = ["businessId", "employeeId", "day"],
        entityColumns = ["businessId", "employeeId", "day"],
    )
    val services: List<AnalyticsDayServiceEntity>,
)
