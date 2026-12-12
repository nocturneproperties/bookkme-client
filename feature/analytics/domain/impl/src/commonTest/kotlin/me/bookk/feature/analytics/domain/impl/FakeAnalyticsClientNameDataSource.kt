package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.core.domain.entity.Error
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientNameDataSource
import kotlin.uuid.Uuid

internal class FakeAnalyticsClientNameDataSource : AnalyticsClientNameDataSource {
    val fetches = mutableListOf<List<Uuid>>()
    var remoteNames: Map<Uuid, AnalyticsClientName.Named> = emptyMap()
    var isRemoteAccessDenied = false
    private val names = MutableStateFlow<Map<Uuid, AnalyticsClientName>>(emptyMap())

    val storedNames: Map<Uuid, AnalyticsClientName>
        get() {
            return names.value
        }

    fun store(names: Map<Uuid, AnalyticsClientName>) {
        this.names.value = names
    }

    override suspend fun fetchClientNames(
        businessId: Uuid,
        clientIds: List<Uuid>,
    ): Map<Uuid, AnalyticsClientName.Named> {
        fetches += clientIds
        if (isRemoteAccessDenied) throw Error.NotFound(IllegalStateException())
        return remoteNames.filterKeys { it in clientIds }
    }

    override fun observeClientNamesInDb(businessId: Uuid): Flow<Map<Uuid, AnalyticsClientName>> {
        return names
    }

    override suspend fun saveClientNamesInDb(
        businessId: Uuid,
        names: Map<Uuid, AnalyticsClientName>,
    ) {
        this.names.value += names
    }
}
