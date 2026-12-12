package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import me.bookk.database.entity.AnalyticsClientNameEntity
import kotlin.uuid.Uuid

@Dao
abstract class AnalyticsClientNameDao {

    @Query("SELECT * FROM analytics_client_name WHERE businessId = :businessId")
    abstract fun observeNames(businessId: Uuid): Flow<List<AnalyticsClientNameEntity>>

    @Transaction
    open suspend fun replaceNames(businessId: Uuid, names: List<AnalyticsClientNameEntity>) {
        deleteNames(businessId, names.map { it.clientId })
        insertNames(names)
    }

    @Query(
        "DELETE FROM analytics_client_name " +
            "WHERE businessId = :businessId AND clientId IN (:clientIds)",
    )
    abstract suspend fun deleteNames(businessId: Uuid, clientIds: List<Uuid>)

    @Insert
    abstract suspend fun insertNames(names: List<AnalyticsClientNameEntity>)

    @Query("DELETE FROM analytics_client_name")
    abstract suspend fun clear()
}
