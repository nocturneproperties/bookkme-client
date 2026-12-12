package me.bookk.feature.analytics.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import me.bookk.database.dao.AnalyticsClientNameDao
import me.bookk.database.entity.AnalyticsClientNameEntity
import kotlin.uuid.Uuid

internal class FakeAnalyticsClientNameDao : AnalyticsClientNameDao() {
    private val names = MutableStateFlow<List<AnalyticsClientNameEntity>>(emptyList())

    override fun observeNames(businessId: Uuid): Flow<List<AnalyticsClientNameEntity>> {
        return names.map { stored -> stored.filter { it.businessId == businessId } }
    }

    override suspend fun deleteNames(businessId: Uuid, clientIds: List<Uuid>) {
        names.value =
            names.value.filterNot { it.businessId == businessId && it.clientId in clientIds }
    }

    override suspend fun insertNames(names: List<AnalyticsClientNameEntity>) {
        this.names.value += names
    }

    override suspend fun clear() {
        names.value = emptyList()
    }
}
