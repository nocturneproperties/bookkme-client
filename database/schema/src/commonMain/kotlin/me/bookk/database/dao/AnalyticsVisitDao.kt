package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import me.bookk.database.entity.AnalyticsScheduledClientEntity
import me.bookk.database.entity.AnalyticsVisitEntity
import me.bookk.database.entity.AnalyticsVisitSyncEntity
import kotlin.uuid.Uuid

@Dao
abstract class AnalyticsVisitDao {

    @Query("SELECT * FROM analytics_visit WHERE businessId = :businessId ORDER BY day, id")
    abstract fun observeVisits(businessId: Uuid): Flow<List<AnalyticsVisitEntity>>

    @Query("SELECT clientId FROM analytics_scheduled_client WHERE businessId = :businessId")
    abstract fun observeScheduledClientIds(businessId: Uuid): Flow<List<Uuid>>

    @Query("SELECT * FROM analytics_visit_sync WHERE businessId = :businessId")
    abstract fun observeSync(businessId: Uuid): Flow<AnalyticsVisitSyncEntity?>

    @Query("SELECT * FROM analytics_visit_sync WHERE businessId = :businessId")
    abstract suspend fun getSync(businessId: Uuid): AnalyticsVisitSyncEntity?

    @Transaction
    open suspend fun replaceVisits(
        businessId: Uuid,
        from: LocalDate?,
        visits: List<AnalyticsVisitEntity>,
        scheduledClients: List<AnalyticsScheduledClientEntity>,
        sync: AnalyticsVisitSyncEntity,
    ) {
        if (from == null) {
            deleteVisits(businessId)
        } else {
            deleteVisitsFrom(businessId, from)
        }
        deleteScheduledClients(businessId)
        deleteSync(businessId)
        insertVisits(visits)
        insertScheduledClients(scheduledClients)
        insertSync(sync)
    }

    @Transaction
    open suspend fun clear() {
        clearVisits()
        clearScheduledClients()
        clearSyncs()
    }

    @Query("DELETE FROM analytics_visit WHERE businessId = :businessId")
    protected abstract suspend fun deleteVisits(businessId: Uuid)

    @Query("DELETE FROM analytics_visit WHERE businessId = :businessId AND day >= :from")
    protected abstract suspend fun deleteVisitsFrom(businessId: Uuid, from: LocalDate)

    @Query("DELETE FROM analytics_scheduled_client WHERE businessId = :businessId")
    protected abstract suspend fun deleteScheduledClients(businessId: Uuid)

    @Query("DELETE FROM analytics_visit_sync WHERE businessId = :businessId")
    protected abstract suspend fun deleteSync(businessId: Uuid)

    @Insert
    protected abstract suspend fun insertVisits(visits: List<AnalyticsVisitEntity>)

    @Insert
    protected abstract suspend fun insertScheduledClients(
        scheduledClients: List<AnalyticsScheduledClientEntity>,
    )

    @Insert
    protected abstract suspend fun insertSync(sync: AnalyticsVisitSyncEntity)

    @Query("DELETE FROM analytics_visit")
    protected abstract suspend fun clearVisits()

    @Query("DELETE FROM analytics_scheduled_client")
    protected abstract suspend fun clearScheduledClients()

    @Query("DELETE FROM analytics_visit_sync")
    protected abstract suspend fun clearSyncs()
}
