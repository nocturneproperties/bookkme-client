package me.bookk.feature.business.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.bookk.database.dao.BusinessLogoDao
import me.bookk.database.entity.BusinessLogoEntity
import kotlin.uuid.Uuid

internal class FakeBusinessLogoDao : BusinessLogoDao() {
    private val logos = MutableStateFlow<Map<Uuid, BusinessLogoEntity>>(emptyMap())

    override fun observeImage(businessId: Uuid): Flow<ByteArray?> {
        return logos.map { it[businessId]?.image }
    }

    override suspend fun getVersion(businessId: Uuid): String? {
        return logos.value[businessId]?.version
    }

    override suspend fun upsert(logo: BusinessLogoEntity) {
        logos.value += logo.businessId to logo
    }

    override suspend fun delete(businessId: Uuid) {
        logos.value -= businessId
    }

    override suspend fun clear() {
        logos.value = emptyMap()
    }
}
