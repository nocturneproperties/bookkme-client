package me.bookk.feature.clients.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.datasource.ClientErrorCodes
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.uuid.Uuid

internal class GetClientImpl(
    private val clientsDataSource: ClientsDataSource,
) : GetClient {
    override fun flow(id: Uuid): Flow<Client?> {
        return clientsDataSource.observeClientDBChanges(id)
    }

    override suspend fun refresh(businessId: Uuid, id: Uuid) {
        val client = runSuspendCatching {
            clientsDataSource.fetchClient(businessId, id)
        }.onBusinessError {
            if (it.errorCode == ClientErrorCodes.CLIENT_NOT_EXISTS) {
                clientsDataSource.deleteClientInDb(id)
                throw GetClient.Error.NotFound()
            }
        }.getOrThrow()

        clientsDataSource.saveClientsInDb(listOf(client))
    }

    override suspend fun invoke(id: Uuid): Client {
        return clientsDataSource.getClient(id)
    }
}
