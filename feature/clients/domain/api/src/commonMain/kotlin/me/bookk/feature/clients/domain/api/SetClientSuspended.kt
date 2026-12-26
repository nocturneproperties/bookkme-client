package me.bookk.feature.clients.domain.api

import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.uuid.Uuid

interface SetClientSuspended {
    suspend operator fun invoke(businessId: Uuid, id: Uuid, suspended: Boolean): Client
}
