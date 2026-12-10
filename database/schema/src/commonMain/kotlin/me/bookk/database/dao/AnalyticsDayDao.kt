package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import me.bookk.database.entity.AnalyticsDayBucketEntity
import me.bookk.database.entity.AnalyticsDayEntity
import me.bookk.database.entity.AnalyticsDayServiceEntity
import me.bookk.database.entity.AnalyticsSyncedDayEntity
import me.bookk.database.relation.AnalyticsDayLocal
import kotlin.uuid.Uuid

@Dao
abstract class AnalyticsDayDao {

    @Transaction
    @Query(
        "SELECT * FROM analytics_day WHERE businessId = :businessId " +
            "AND day BETWEEN :from AND :to ORDER BY day, employeeId",
    )
    abstract fun observeDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsDayLocal>>

    @Query(
        "SELECT * FROM analytics_synced_day WHERE businessId = :businessId " +
            "AND day BETWEEN :from AND :to ORDER BY day",
    )
    abstract fun observeSyncedDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsSyncedDayEntity>>

    @Query(
        "SELECT * FROM analytics_synced_day WHERE businessId = :businessId " +
            "AND day BETWEEN :from AND :to ORDER BY day",
    )
    abstract suspend fun getSyncedDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsSyncedDayEntity>

    @Transaction
    open suspend fun replaceRange(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        days: List<AnalyticsDayLocal>,
        syncedDays: List<AnalyticsSyncedDayEntity>,
    ) {
        deleteDays(businessId, from, to)
        deleteSyncedDays(businessId, from, to)
        insertDays(days.map { it.entity })
        insertBuckets(days.flatMap { it.buckets })
        insertServices(days.flatMap { it.services })
        insertSyncedDays(syncedDays)
    }

    @Transaction
    open suspend fun clear() {
        clearDays()
        clearSyncedDays()
    }

    @Query("DELETE FROM analytics_day WHERE businessId = :businessId AND day BETWEEN :from AND :to")
    protected abstract suspend fun deleteDays(businessId: Uuid, from: LocalDate, to: LocalDate)

    @Query(
        "DELETE FROM analytics_synced_day WHERE businessId = :businessId " +
            "AND day BETWEEN :from AND :to",
    )
    protected abstract suspend fun deleteSyncedDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    )

    @Insert
    protected abstract suspend fun insertDays(days: List<AnalyticsDayEntity>)

    @Insert
    protected abstract suspend fun insertBuckets(buckets: List<AnalyticsDayBucketEntity>)

    @Insert
    protected abstract suspend fun insertServices(services: List<AnalyticsDayServiceEntity>)

    @Insert
    protected abstract suspend fun insertSyncedDays(syncedDays: List<AnalyticsSyncedDayEntity>)

    @Query("DELETE FROM analytics_day")
    protected abstract suspend fun clearDays()

    @Query("DELETE FROM analytics_synced_day")
    protected abstract suspend fun clearSyncedDays()
}
