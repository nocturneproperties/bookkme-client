package me.bookk.feature.business.domain.datasource

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface DashboardSetupDataSource {
    fun observeNotificationsStepSkipped(): Flow<Boolean>
    suspend fun saveNotificationsStepSkipped()
    fun observeSetupFinished(businessId: Uuid): Flow<Boolean>
    suspend fun saveSetupFinished(businessId: Uuid)
}
