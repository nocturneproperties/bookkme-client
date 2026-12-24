package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import me.bookk.database.entity.AppointmentRequestConflictEntity
import me.bookk.database.relation.AppointmentRequestConflictLocal
import kotlin.uuid.Uuid

@Dao
abstract class AppointmentRequestConflictDao {

    @Transaction
    @Query("SELECT * FROM appointment_request_conflict WHERE businessId = :businessId")
    abstract fun observeForBusiness(businessId: Uuid): Flow<List<AppointmentRequestConflictLocal>>

    @Transaction
    @Query("SELECT * FROM appointment_request_conflict WHERE requestId = :requestId")
    abstract fun observeForRequest(requestId: Uuid): Flow<List<AppointmentRequestConflictLocal>>

    @Transaction
    open suspend fun replaceForRequests(
        requestIds: List<Uuid>,
        conflicts: List<AppointmentRequestConflictEntity>,
    ) {
        deleteForRequests(requestIds)
        deleteWithoutRequest()
        insertConflicts(conflicts)
    }

    @Query("DELETE FROM appointment_request_conflict WHERE requestId IN (:requestIds)")
    abstract suspend fun deleteForRequests(requestIds: List<Uuid>)

    @Query(
        "DELETE FROM appointment_request_conflict WHERE requestId NOT IN (SELECT id FROM appointment_request)",
    )
    abstract suspend fun deleteWithoutRequest()

    @Insert
    abstract suspend fun insertConflicts(conflicts: List<AppointmentRequestConflictEntity>)

    @Query("DELETE FROM appointment_request_conflict")
    abstract suspend fun clear()
}
