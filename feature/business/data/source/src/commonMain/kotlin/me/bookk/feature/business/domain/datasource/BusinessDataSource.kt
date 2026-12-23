package me.bookk.feature.business.domain.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.TimeZone
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessLink
import me.bookk.feature.business.domain.api.entity.UserBusinessInfo
import kotlin.uuid.Uuid

interface BusinessDataSource {
    suspend fun createBusiness(name: String, currencyCode: String, timeZone: TimeZone): Business
    suspend fun updateBusiness(business: Business)
    suspend fun clearBusinessTable()
    suspend fun saveBusinessInDB(business: Business)
    suspend fun saveBusinessListInDB(businesses: List<Business>)
    suspend fun saveBusinessListWithDashboardInDB(
        businesses: List<Business>,
        dashboardBusinessId: Uuid?,
    )
    suspend fun clearDemoInDb()
    suspend fun getBusinessIdsInDb(): List<Uuid>
    suspend fun deleteBusinessesInDb(ids: List<Uuid>)
    suspend fun getBusinessesFromRemote(): UserBusinessInfo
    suspend fun getBusinessById(id: Uuid): Business?
    suspend fun getBusinessesByIdsFromRemote(ids: Set<Uuid>): List<Business>
    suspend fun resolveLink(name: String): BusinessLink
    fun observeBusinessesInDb(ids: Set<Uuid>): Flow<List<Business>>
    suspend fun saveDashboardBusinessId(id: Uuid?)
    fun getDashboardBusinessIdFlow(): Flow<Uuid?>
    fun observeBusinessDBChanges(businessId: Uuid): Flow<Business?>
    fun observeAllBusinessesInDb(): Flow<List<Business>>
    fun observeUserBusinessInfoInDb(): Flow<UserBusinessInfo>
    suspend fun setDashboardBusinessOnRemote(businessId: Uuid)
}
