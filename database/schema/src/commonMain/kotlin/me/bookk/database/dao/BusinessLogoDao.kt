package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import me.bookk.database.entity.BusinessLogoEntity
import kotlin.uuid.Uuid

@Dao
abstract class BusinessLogoDao {

    @Query("SELECT image FROM business_logo WHERE businessId = :businessId")
    abstract fun observeImage(businessId: Uuid): Flow<ByteArray?>

    @Query("SELECT version FROM business_logo WHERE businessId = :businessId")
    abstract suspend fun getVersion(businessId: Uuid): String?

    @Upsert
    abstract suspend fun upsert(logo: BusinessLogoEntity)

    @Query("DELETE FROM business_logo WHERE businessId = :businessId")
    abstract suspend fun delete(businessId: Uuid)

    @Query("DELETE FROM business_logo")
    abstract suspend fun clear()
}
