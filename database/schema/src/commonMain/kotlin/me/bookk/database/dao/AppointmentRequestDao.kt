package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import me.bookk.database.entity.AppointmentRequestEntity
import me.bookk.database.entity.AppointmentRequestServiceSnapshotEntity
import me.bookk.database.relation.AppointmentRequestLocal
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Dao
abstract class AppointmentRequestDao {

    @Transaction
    @Query("SELECT * FROM appointment_request WHERE businessId = :businessId")
    abstract fun observeForBusiness(businessId: Uuid): Flow<List<AppointmentRequestLocal>>

    @Transaction
    @Query("SELECT * FROM appointment_request WHERE id = :id")
    abstract fun observeById(id: Uuid): Flow<AppointmentRequestLocal?>

    @Transaction
    @Query(
        "SELECT * FROM appointment_request WHERE status IN (:statuses) AND (:startsAfter IS NULL OR date > :startsAfter) ORDER BY date",
    )
    abstract fun observeByStatuses(
        statuses: List<String>,
        startsAfter: Instant?,
    ): Flow<List<AppointmentRequestLocal>>

    @Query(
        "SELECT id FROM appointment_request WHERE status IN (:statuses) AND (:from IS NULL OR date >= :from) AND (:to IS NULL OR date <= :to)",
    )
    abstract suspend fun getIdsByStatusesBetween(
        statuses: List<String>,
        from: Instant?,
        to: Instant?,
    ): List<Uuid>

    @Query("SELECT id FROM appointment_request WHERE businessId = :businessId")
    abstract suspend fun getIdsForBusiness(businessId: Uuid): List<Uuid>

    @Query("UPDATE appointment_request SET status = :status WHERE id = :id")
    abstract suspend fun updateStatus(id: Uuid, status: String)

    @Query("DELETE FROM appointment_request WHERE id IN (:ids)")
    abstract suspend fun deleteByIds(ids: List<Uuid>)

    @Query("DELETE FROM appointment_request")
    abstract suspend fun clear()

    @Upsert
    abstract suspend fun upsertRequests(requests: List<AppointmentRequestEntity>)

    @Query("DELETE FROM appointment_request_service_snapshot WHERE requestId IN (:requestIds)")
    abstract suspend fun deleteServicesForRequests(requestIds: List<Uuid>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertServices(services: List<AppointmentRequestServiceSnapshotEntity>)

    @Transaction
    open suspend fun upsertWithServices(
        requests: List<AppointmentRequestEntity>,
        services: List<AppointmentRequestServiceSnapshotEntity>,
    ) {
        upsertRequests(requests)
        deleteServicesForRequests(requests.map { it.id })
        insertServices(services)
    }
}
