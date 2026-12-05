package me.bookk.feature.business.domain.api.notifications

import kotlinx.coroutines.flow.Flow

interface SyncPushTokenWithPermission {
    operator fun invoke(): Flow<Unit>
}
