package me.bookk.feature.business.domain.api.business

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface GetBusinessLogo {
    fun flow(businessId: Uuid): Flow<ByteArray?>
    suspend fun refresh(businessId: Uuid)
}
