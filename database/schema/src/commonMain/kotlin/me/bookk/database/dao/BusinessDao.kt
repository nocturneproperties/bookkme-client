package me.bookk.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import me.bookk.database.entity.BusinessDayOffEntity
import me.bookk.database.entity.BusinessDayScheduleEntity
import me.bookk.database.entity.BusinessEntity
import me.bookk.database.entity.BusinessExtraWorkDayEntity
import me.bookk.database.entity.BusinessWorkHourEntity
import me.bookk.database.entity.DashboardBusinessEntity
import me.bookk.database.relation.BusinessLocal
import me.bookk.database.relation.DashboardFlaggedBusinessLocal
import kotlin.uuid.Uuid

@Dao
abstract class BusinessDao {
    @Transaction
    @Query("select * from business where id = :id")
    abstract suspend fun queryBusiness(id: Uuid): BusinessLocal?

    @Transaction
    @Query("select * from business where id = :businessId")
    abstract fun observeBusiness(businessId: Uuid): Flow<BusinessLocal?>

    @Transaction
    @Query("select * from business")
    abstract fun observeAllBusinesses(): Flow<List<BusinessLocal>>

    @Transaction
    @Query("select * from business where id in (:ids)")
    abstract fun observeBusinesses(ids: List<Uuid>): Flow<List<BusinessLocal>>

    @Transaction
    @Query(
        "select business.*, exists(select 1 from dashboard_business " +
            "where dashboard_business.businessId = business.id) as isDashboard " +
            "from business",
    )
    abstract fun observeAllBusinessesWithDashboardFlag(): Flow<List<DashboardFlaggedBusinessLocal>>

    @Insert
    abstract suspend fun insertBusiness(entity: BusinessEntity)

    @Upsert
    abstract suspend fun upsertBusiness(entity: BusinessEntity)

    @Upsert
    abstract suspend fun upsertBusiness(entity: List<BusinessEntity>)

    @Query("delete from business")
    abstract suspend fun clear()

    @Query("select businessId from dashboard_business")
    abstract fun observeDashboardBusinessId(): Flow<Uuid?>

    @Upsert
    abstract suspend fun upsertDashboardBusiness(entity: DashboardBusinessEntity)

    @Query("delete from dashboard_business")
    abstract suspend fun clearDashboardBusiness()

    @Query(
        """
        UPDATE business
        SET isDemo = 0, demoStartedAt = NULL, demoExpiresAt = NULL, demoKind = NULL
        WHERE isDemo = 1
        """,
    )
    abstract suspend fun clearDemo()

    @Query("select id from business")
    abstract suspend fun getIds(): List<Uuid>

    @Query("delete from business where id in (:ids)")
    abstract suspend fun deleteByIds(ids: List<Uuid>)

    @Query("DELETE FROM business_day_schedule WHERE businessId = :businessId")
    abstract suspend fun deleteDaySchedules(businessId: Uuid)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertDaySchedules(daySchedules: List<BusinessDayScheduleEntity>)

    @Query("DELETE FROM business_working_time WHERE businessId = :businessId")
    abstract suspend fun deleteWorkHours(businessId: Uuid)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertWorkHours(workHours: List<BusinessWorkHourEntity>)

    @Query("DELETE FROM business_day_off WHERE businessId = :businessId")
    abstract suspend fun deleteDayOffs(businessId: Uuid)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertDayOffs(dayOffs: List<BusinessDayOffEntity>)

    @Query("DELETE FROM business_extra_work_day WHERE businessId = :businessId")
    abstract suspend fun deleteExtraWorkDays(businessId: Uuid)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertExtraWorkDays(extraWorkDays: List<BusinessExtraWorkDayEntity>)

    @Transaction
    open suspend fun upsertWithChildren(
        business: BusinessEntity,
        daySchedules: List<BusinessDayScheduleEntity>,
        workHours: List<BusinessWorkHourEntity>,
        dayOffs: List<BusinessDayOffEntity>,
        extraWorkDays: List<BusinessExtraWorkDayEntity>,
    ) {
        upsertBusiness(business)
        deleteDaySchedules(business.id)
        insertDaySchedules(daySchedules)
        deleteWorkHours(business.id)
        insertWorkHours(workHours)
        deleteDayOffs(business.id)
        insertDayOffs(dayOffs)
        deleteExtraWorkDays(business.id)
        insertExtraWorkDays(extraWorkDays)
    }

    @Transaction
    open suspend fun upsertAllWithChildren(
        businesses: List<BusinessEntity>,
        daySchedules: List<BusinessDayScheduleEntity>,
        workHours: List<BusinessWorkHourEntity>,
        dayOffs: List<BusinessDayOffEntity>,
        extraWorkDays: List<BusinessExtraWorkDayEntity>,
    ) {
        upsertBusiness(businesses)
        businesses.forEach { business ->
            deleteDaySchedules(business.id)
            deleteWorkHours(business.id)
            deleteDayOffs(business.id)
            deleteExtraWorkDays(business.id)
        }
        insertDaySchedules(daySchedules)
        insertWorkHours(workHours)
        insertDayOffs(dayOffs)
        insertExtraWorkDays(extraWorkDays)
    }

    @Transaction
    open suspend fun setDashboardBusiness(businessId: Uuid?) {
        if (businessId == null) {
            clearDashboardBusiness()
        } else {
            upsertDashboardBusiness(DashboardBusinessEntity(businessId))
        }
    }

    @Transaction
    open suspend fun upsertAllWithChildrenAndDashboard(
        businesses: List<BusinessEntity>,
        daySchedules: List<BusinessDayScheduleEntity>,
        workHours: List<BusinessWorkHourEntity>,
        dayOffs: List<BusinessDayOffEntity>,
        extraWorkDays: List<BusinessExtraWorkDayEntity>,
        dashboardBusinessId: Uuid?,
    ) {
        upsertAllWithChildren(businesses, daySchedules, workHours, dayOffs, extraWorkDays)
        setDashboardBusiness(dashboardBusinessId)
    }
}
