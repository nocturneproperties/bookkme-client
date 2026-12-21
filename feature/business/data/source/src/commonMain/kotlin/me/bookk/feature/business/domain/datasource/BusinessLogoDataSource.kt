package me.bookk.feature.business.domain.datasource

import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface BusinessLogoDataSource {
    suspend fun uploadLogo(businessId: Uuid, image: ByteArray): String
    suspend fun downloadLogo(businessId: Uuid, version: String): ByteArray
    suspend fun getLogoVersionInDb(businessId: Uuid): String?
    suspend fun saveLogoInDb(businessId: Uuid, version: String, image: ByteArray)
    suspend fun deleteLogoInDb(businessId: Uuid)
    fun observeLogoInDb(businessId: Uuid): Flow<ByteArray?>
}
