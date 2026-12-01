package me.bookk.feature.clients.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.uuid.Uuid

interface GetClient {
    fun flow(id: Uuid): Flow<Client?>

    suspend fun refresh(businessId: Uuid, id: Uuid)

    suspend operator fun invoke(id: Uuid): Client

    sealed interface Error {
        class NotFound :
            Exception(),
            Error
    }
}
