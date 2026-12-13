package me.bookk.feature.clients.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.clients.domain.api.ObserveCachedClients
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.uuid.Uuid

internal class ObserveCachedClientsImpl(
    private val clientsDataSource: ClientsDataSource,
) : ObserveCachedClients {
    override fun invoke(businessId: Uuid): Flow<List<Client>> {
        return clientsDataSource.observeClientsDBChanges(businessId)
    }
}
