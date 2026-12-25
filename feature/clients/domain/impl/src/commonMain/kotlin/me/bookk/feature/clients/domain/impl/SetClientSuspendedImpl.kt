package me.bookk.feature.clients.domain.impl

import me.bookk.feature.clients.domain.api.SetClientSuspended
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.uuid.Uuid

internal class SetClientSuspendedImpl(
    private val clientsDataSource: ClientsDataSource,
) : SetClientSuspended {
    override suspend fun invoke(businessId: Uuid, id: Uuid, suspended: Boolean): Client {
        return clientsDataSource.setClientSuspended(businessId, id, suspended)
            .also { clientsDataSource.saveClientsInDb(listOf(it)) }
    }
}
