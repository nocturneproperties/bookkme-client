package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import me.bookk.database.entity.AnalyticsClientCountsEntity
import kotlin.uuid.Uuid

@Dao
abstract class AnalyticsClientCountsDao {

    @Query(
        "SELECT * FROM analytics_client_counts WHERE businessId = :businessId " +
            "AND periodStart = :periodStart AND periodEnd = :periodEnd",
    )
    abstract fun observeCounts(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): Flow<AnalyticsClientCountsEntity?>

    @Query(
        "SELECT * FROM analytics_client_counts WHERE businessId = :businessId " +
            "AND periodStart = :periodStart AND periodEnd = :periodEnd",
    )
    abstract suspend fun getCounts(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    ): AnalyticsClientCountsEntity?

    @Transaction
    open suspend fun replaceCounts(counts: AnalyticsClientCountsEntity) {
        deleteCounts(counts.businessId, counts.periodStart, counts.periodEnd)
        insertCounts(counts)
    }

    @Query(
        "DELETE FROM analytics_client_counts WHERE businessId = :businessId " +
            "AND periodStart = :periodStart AND periodEnd = :periodEnd",
    )
    abstract suspend fun deleteCounts(
        businessId: Uuid,
        periodStart: LocalDate,
        periodEnd: LocalDate,
    )

    @Insert
    abstract suspend fun insertCounts(counts: AnalyticsClientCountsEntity)

    @Query("DELETE FROM analytics_client_counts")
    abstract suspend fun clear()
}
