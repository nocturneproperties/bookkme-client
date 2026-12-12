package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientNameDataSource
import me.bookk.feature.clients.domain.api.ObserveCachedClients
import kotlin.uuid.Uuid

internal class AnalyticsClientNames(
    private val observeCachedClients: ObserveCachedClients,
    private val dataSource: AnalyticsClientNameDataSource,
) {
    fun flow(businessId: Uuid): Flow<Map<Uuid, AnalyticsClientName>> {
        return combine(
            dataSource.observeClientNamesInDb(businessId),
            observeCachedClients(businessId),
        ) { stored, cached ->
            stored + cached.associate { it.id to AnalyticsClientName.Named(it.name, it.lastName) }
        }
    }

    suspend fun resolve(businessId: Uuid, clientIds: List<Uuid>) {
        val known = flow(businessId).first()
        val chunks = clientIds
            .distinct()
            .filterNot { it in known }
            .chunked(MAX_CLIENTS_PER_REQUEST)
        for (chunk in chunks) {
            val result = runSuspendCatching { dataSource.fetchClientNames(businessId, chunk) }
            if (result.exceptionOrNull() is Error.NotFound) break
            val names = result.getOrThrow()
            dataSource.saveClientNamesInDb(
                businessId,
                chunk.associateWith { names[it] ?: AnalyticsClientName.Removed },
            )
        }
    }

    private companion object {
        const val MAX_CLIENTS_PER_REQUEST = 100
    }
}
