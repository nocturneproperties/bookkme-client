package me.bookk.feature.services.domain.api.service

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee
import kotlin.uuid.Uuid

interface GetServiceEmployees {
    fun flow(businessId: Uuid): Flow<List<ServiceEmployee>>
    suspend fun refresh(businessId: Uuid)
}
