package me.bookk.feature.booking.demo.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.bookk.feature.booking.domain.api.GetBusinessMessage
import kotlin.uuid.Uuid

internal class DemoGetBusinessMessage : GetBusinessMessage {
    override fun flow(businessId: Uuid): Flow<String?> {
        return flowOf(null)
    }

    override suspend fun refresh(businessId: Uuid) {
    }
}
