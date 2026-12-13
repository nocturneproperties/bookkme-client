package me.bookk.feature.clients.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.uuid.Uuid

interface ObserveCachedClients {
    operator fun invoke(businessId: Uuid): Flow<List<Client>>
}
