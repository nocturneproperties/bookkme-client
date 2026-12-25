package me.bookk.feature.clients.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.core.domain.pagination.Page
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.api.entity.ClientImportEntry
import me.bookk.feature.clients.domain.api.entity.ClientImportResult
import kotlin.time.Instant
import kotlin.uuid.Uuid

interface ClientsDataSource {
    suspend fun getClients(businessId: Uuid, search: String?, cursor: String?): Page<Client>
    fun observeClientsDBChanges(businessId: Uuid): Flow<List<Client>>
    suspend fun getClient(id: Uuid): Client
    suspend fun fetchClient(businessId: Uuid, id: Uuid): Client
    fun observeClientDBChanges(id: Uuid): Flow<Client?>
    suspend fun createClient(client: Client): Client
    suspend fun importClients(
        businessId: Uuid,
        entries: List<ClientImportEntry>,
    ): ClientImportResult
    suspend fun updateClient(client: Client): Client
    suspend fun setClientSuspended(businessId: Uuid, id: Uuid, suspended: Boolean): Client
    suspend fun deleteClient(businessId: Uuid, id: Uuid, confirmationToken: String)
    suspend fun saveClientsInDb(clients: List<Client>)
    suspend fun deleteClientInDb(id: Uuid)
    suspend fun getClientIdsInDb(businessId: Uuid): List<Uuid>
    suspend fun deleteClientsInDb(ids: List<Uuid>)
    suspend fun getLastSyncedAt(businessId: Uuid): Instant?
    suspend fun saveLastSyncedAt(businessId: Uuid)
}
