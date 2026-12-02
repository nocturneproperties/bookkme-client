package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import me.bookk.database.entity.AppointmentAdjustmentServiceEntity
import me.bookk.database.entity.AppointmentEntity
import me.bookk.database.entity.AppointmentServiceSnapshotEntity
import me.bookk.database.relation.AppointmentLocal
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Dao
abstract class AppointmentDao {

    @Transaction
    @Query(
        "SELECT * FROM appointment WHERE businessId = :businessId " +
            "AND (:anyStatus OR status IN (:statuses)) " +
            "AND (:clientId IS NULL OR clientId = :clientId) " +
            "AND (:employeeId IS NULL OR employeeId = :employeeId) " +
            "AND (:from IS NULL OR date >= :from) " +
            "AND (:until IS NULL OR date < :until) " +
            "ORDER BY date DESC, id DESC",
    )
    abstract fun observeHistory(
        businessId: Uuid,
        anyStatus: Boolean,
        statuses: List<String>,
        clientId: Uuid?,
        employeeId: Uuid?,
        from: Instant?,
        until: Instant?,
    ): Flow<List<AppointmentLocal>>

    @Query(
        "SELECT id FROM appointment WHERE businessId = :businessId AND (:from IS NULL OR date >= :from) AND (:to IS NULL OR date <= :to)",
    )
    abstract suspend fun getIdsBetween(businessId: Uuid, from: Instant?, to: Instant?): List<Uuid>

    @Transaction
    @Query("SELECT * FROM appointment WHERE id = :id")
    abstract suspend fun getById(id: Uuid): AppointmentLocal

    @Transaction
    @Query(
        "SELECT * FROM appointment WHERE businessId = :businessId AND date >= :startOfDay AND date < :endOfDay",
    )
    abstract suspend fun getForDate(
        businessId: Uuid,
        startOfDay: Instant,
        endOfDay: Instant,
    ): List<AppointmentLocal>

    @Transaction
    @Query(
        "SELECT * FROM appointment WHERE businessId = :businessId AND date >= :startOfDay AND date < :endOfDay AND (:employeeId IS NULL OR employeeId = :employeeId)",
    )
    abstract fun observeForDate(
        businessId: Uuid,
        startOfDay: Instant,
        endOfDay: Instant,
        employeeId: Uuid?,
    ): Flow<List<AppointmentLocal>>

    @Query(
        "SELECT id FROM appointment WHERE businessId = :businessId AND date >= :startOfDay AND date < :endOfDay AND (:employeeId IS NULL OR employeeId = :employeeId)",
    )
    abstract suspend fun getIdsForDate(
        businessId: Uuid,
        startOfDay: Instant,
        endOfDay: Instant,
        employeeId: Uuid?,
    ): List<Uuid>

    @Transaction
    @Query("SELECT * FROM appointment WHERE id = :id")
    abstract fun observeById(id: Uuid): Flow<AppointmentLocal?>

    @Transaction
    @Query("SELECT * FROM appointment WHERE status IN (:statuses) ORDER BY date")
    abstract fun observeByStatuses(statuses: List<String>): Flow<List<AppointmentLocal>>

    @Query(
        "SELECT id FROM appointment WHERE status IN (:statuses) AND (:from IS NULL OR date >= :from) AND (:to IS NULL OR date <= :to)",
    )
    abstract suspend fun getIdsByStatusesBetween(
        statuses: List<String>,
        from: Instant?,
        to: Instant?,
    ): List<Uuid>

    @Query("DELETE FROM appointment WHERE id IN (:ids)")
    abstract suspend fun deleteByIds(ids: List<Uuid>)

    @Query("DELETE FROM appointment")
    abstract suspend fun clear()

    @Upsert
    abstract suspend fun upsertAppointments(appointments: List<AppointmentEntity>)

    @Query("DELETE FROM appointment_service_snapshot WHERE appointmentId IN (:appointmentIds)")
    abstract suspend fun deleteServicesForAppointments(appointmentIds: List<Uuid>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertServices(services: List<AppointmentServiceSnapshotEntity>)

    @Query("DELETE FROM appointment_adjustment_service WHERE appointmentId IN (:appointmentIds)")
    abstract suspend fun deleteAdjustmentServicesForAppointments(appointmentIds: List<Uuid>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAdjustmentServices(
        services: List<AppointmentAdjustmentServiceEntity>,
    )

    @Transaction
    open suspend fun upsertWithServices(
        appointments: List<AppointmentEntity>,
        services: List<AppointmentServiceSnapshotEntity>,
        adjustmentServices: List<AppointmentAdjustmentServiceEntity>,
    ) {
        val appointmentIds = appointments.map { it.id }
        upsertAppointments(appointments)
        deleteServicesForAppointments(appointmentIds)
        deleteAdjustmentServicesForAppointments(appointmentIds)
        insertServices(services)
        insertAdjustmentServices(adjustmentServices)
    }
}
