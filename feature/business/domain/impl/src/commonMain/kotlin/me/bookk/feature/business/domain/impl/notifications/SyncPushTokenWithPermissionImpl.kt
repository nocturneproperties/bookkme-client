package me.bookk.feature.business.domain.impl.notifications

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import library.permissions.api.PermissionManager
import library.permissions.api.PermissionType
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.business.domain.api.notifications.SyncPushTokenWithPermission
import me.bookk.feature.settings.domain.api.UpdateNotificationToken

internal class SyncPushTokenWithPermissionImpl(
    private val permissionManager: PermissionManager,
    private val updateNotificationToken: UpdateNotificationToken,
) : SyncPushTokenWithPermission {

    override fun invoke(): Flow<Unit> {
        return permissionManager.observeStatus(PermissionType.NOTIFICATIONS)
            .map { runSuspendCatching { updateNotificationToken() }.getOrDefault(Unit) }
    }
}
