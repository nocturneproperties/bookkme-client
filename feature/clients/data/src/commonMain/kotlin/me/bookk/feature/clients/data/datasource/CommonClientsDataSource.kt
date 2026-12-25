package me.bookk.feature.clients.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.delete
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.patch
import io.ktor.client.plugins.resources.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.set
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.core.domain.pagination.Page
import me.bookk.database.dao.ClientsDao
import me.bookk.feature.clients.data.mapping.toDbEntity
import me.bookk.feature.clients.data.mapping.toDomain
import me.bookk.feature.clients.data.mapping.toRemote
import me.bookk.feature.clients.data.mapping.toUpdateRemote
import me.bookk.feature.clients.data.remote.api.ClientsRouting.Api
import me.bookk.feature.clients.data.remote.model.ClientImportEntryRemote
import me.bookk.feature.clients.data.remote.model.ClientImportRequest
import me.bookk.feature.clients.data.remote.model.ClientImportResultRemote
import me.bookk.feature.clients.data.remote.model.ClientPageRemote
import me.bookk.feature.clients.data.remote.model.ClientRemote
import me.bookk.feature.clients.data.remote.model.ClientUpdateRemote
import me.bookk.feature.clients.data.remote.model.DeleteClientRequest
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.api.entity.ClientImportEntry
import me.bookk.feature.clients.domain.api.entity.ClientImportResult
import me.bookk.feature.clients.domain.datasource.ClientsDataSource
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class CommonClientsDataSource(
    private val httpClient: HttpClient,
    private val clientsDao: ClientsDao,
    preferenceProvider: PreferenceProvider,
) : DataSource(),
    ClientsDataSource,
    LogOutAction {

    private val preferences = preferenceProvider.get("clients_prefs")

    override suspend fun getClients(
        businessId: Uuid,
        search: String?,
        cursor: String?,
    ): Page<Client> {
        return mapExceptions {
            httpClient.get(Api.ClientList(businessId = businessId, cursor = cursor, query = search))
                .body<ClientPageRemote>()
                .toDomain(businessId)
        }
    }

    override fun observeClientsDBChanges(businessId: Uuid): Flow<List<Client>> {
        return clientsDao.observeClients(businessId)
            .map { clients -> clients.map { it.toDomain() } }
            .mapErrors()
    }

    override suspend fun getClient(id: Uuid): Client {
        return mapExceptions {
            clientsDao.getById(id).toDomain()
        }
    }

    override suspend fun fetchClient(businessId: Uuid, id: Uuid): Client {
        return mapExceptions {
            httpClient.get(Api.Clients.Id(Api.Clients(businessId = businessId), id = id))
                .body<ClientRemote>()
                .toDomain(businessId)
        }
    }

    override fun observeClientDBChanges(id: Uuid): Flow<Client?> {
        return clientsDao.observeById(id)
            .map { it?.toDomain() }
            .mapErrors()
    }

    override suspend fun createClient(client: Client): Client {
        return mapExceptions {
            httpClient.post(Api.Clients(businessId = client.businessId)) {
                setBody(client.toRemote())
            }
                .body<ClientRemote>()
                .toDomain(client.businessId)
        }
    }

    override suspend fun importClients(
        businessId: Uuid,
        entries: List<ClientImportEntry>,
    ): ClientImportResult {
        return mapExceptions {
            httpClient.post(Api.Clients.Import(Api.Clients(businessId = businessId))) {
                setBody(ClientImportRequest(clients = entries.map(ClientImportEntryRemote::from)))
            }
                .body<ClientImportResultRemote>()
                .toDomain(businessId)
        }
    }

    override suspend fun updateClient(client: Client): Client {
        return mapExceptions {
            httpClient.patch(
                Api.Clients.Id(Api.Clients(businessId = client.businessId), id = client.id),
            ) {
                setBody(client.toUpdateRemote())
            }
                .body<ClientRemote>()
                .toDomain(client.businessId)
        }
    }

    override suspend fun setClientSuspended(
        businessId: Uuid,
        id: Uuid,
        suspended: Boolean,
    ): Client {
        return mapExceptions {
            httpClient.patch(Api.Clients.Id(Api.Clients(businessId = businessId), id = id)) {
                setBody(ClientUpdateRemote(id = id, suspended = suspended))
            }
                .body<ClientRemote>()
                .toDomain(businessId)
        }
    }

    override suspend fun deleteClient(businessId: Uuid, id: Uuid, confirmationToken: String) {
        mapExceptions {
            httpClient.delete(Api.Clients.Id(Api.Clients(businessId = businessId), id = id)) {
                setBody(DeleteClientRequest(confirmationToken))
            }
        }
    }

    override suspend fun saveClientsInDb(clients: List<Client>) {
        mapExceptions { clientsDao.upsert(clients.map(Client::toDbEntity)) }
    }

    override suspend fun deleteClientInDb(id: Uuid) {
        mapExceptions { clientsDao.deleteWithAppointmentCaches(id) }
    }

    override suspend fun getClientIdsInDb(businessId: Uuid): List<Uuid> {
        return mapExceptions { clientsDao.getIds(businessId) }
    }

    override suspend fun deleteClientsInDb(ids: List<Uuid>) {
        mapExceptions {
            ids.chunked(DELETE_CHUNK_SIZE).forEach { chunk -> clientsDao.deleteByIds(chunk) }
        }
    }

    override suspend fun getLastSyncedAt(businessId: Uuid): Instant? {
        return preferences.get(Key.lastSyncedAt(businessId))?.let {
            Instant.fromEpochMilliseconds(it)
        }
    }

    override suspend fun saveLastSyncedAt(businessId: Uuid) {
        preferences.set(Key.lastSyncedAt(businessId), Clock.System.now().toEpochMilliseconds())
    }

    override suspend fun doOnLogOut() {
        preferences.clear()
        clientsDao.clear()
    }

    private object Key {
        fun lastSyncedAt(businessId: Uuid) = Preferences.Key<Long>("last_synced_at_$businessId")
    }
}
