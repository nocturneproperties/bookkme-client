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
        val unknownIds = unknownIds(businessId, clientIds)

        for (chunk in unknownIds.chunked(MAX_CLIENTS_PER_REQUEST)) {
            val names = fetch(businessId, chunk) ?: break
            save(businessId, chunk, names)
        }
    }

    private suspend fun unknownIds(businessId: Uuid, clientIds: List<Uuid>): List<Uuid> {
        val known = flow(businessId).first()
        return clientIds.distinct().filterNot { it in known }
    }

    private suspend fun fetch(
        businessId: Uuid,
        clientIds: List<Uuid>,
    ): Map<Uuid, AnalyticsClientName.Named>? {
        val result = runSuspendCatching { dataSource.fetchClientNames(businessId, clientIds) }
        if (result.exceptionOrNull() is Error.NotFound) return null

        return result.getOrThrow()
    }

    private suspend fun save(
        businessId: Uuid,
        clientIds: List<Uuid>,
        names: Map<Uuid, AnalyticsClientName.Named>,
    ) {
        val stored = clientIds.associateWith { names[it] ?: AnalyticsClientName.Removed }
        dataSource.saveClientNamesInDb(businessId, stored)
    }

    private companion object {
        const val MAX_CLIENTS_PER_REQUEST = 100
    }
}
