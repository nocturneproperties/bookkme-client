package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import library.permissions.api.PermissionManager
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType
import me.bookk.core.domain.fetch.BackgroundDataFetchAction
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.settings.domain.api.UpdateNotificationToken
import me.bookk.feature.settings.domain.api.entity.SyncedNotificationToken
import me.bookk.feature.settings.domain.datasource.NotificationSettingsDataSource
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

internal class UpdateNotificationTokenImpl(
    private val notificationSettingsDataSource: NotificationSettingsDataSource,
    private val deviceDataSource: DeviceDataSource,
    private val permissionManager: PermissionManager,
    private val clock: Clock,
) : UpdateNotificationToken,
    BackgroundDataFetchAction {

    private val syncMutex = Mutex()

    override suspend fun invoke(token: String) {
        notificationSettingsDataSource.saveNotificationToken(token)
        sync(token)
    }

    override suspend fun invoke() {
        notificationSettingsDataSource.getNotificationToken()?.let { sync(it) }
    }

    override suspend fun doOnBackgroundDataFetch() {
        invoke()
    }

    private suspend fun sync(token: String) {
        syncMutex.withLock {
            val wanted = SyncedNotificationToken(
                deviceUuid = deviceDataSource.getOrCreateDeviceUUID(),
                token = token.takeIf { isNotificationsAllowed() },
                syncedAt = clock.now(),
            )
            if (!notificationSettingsDataSource.getSyncedNotificationToken().isRecentSyncOf(
                    wanted,
                )
            ) {
                send(wanted)
                notificationSettingsDataSource.saveSyncedNotificationToken(wanted)
            }
        }
    }

    private fun SyncedNotificationToken?.isRecentSyncOf(wanted: SyncedNotificationToken): Boolean {
        return this != null &&
            deviceUuid == wanted.deviceUuid &&
            token == wanted.token &&
            wanted.syncedAt - syncedAt < RESYNC_INTERVAL
    }

    private suspend fun isNotificationsAllowed(): Boolean {
        return permissionManager.status(PermissionType.NOTIFICATIONS) == PermissionStatus.GRANTED
    }

    private suspend fun send(synced: SyncedNotificationToken) {
        val token = synced.token
        if (token != null) {
            notificationSettingsDataSource.updateNotificationToken(synced.deviceUuid, token)
        } else {
            notificationSettingsDataSource.removeNotificationToken(synced.deviceUuid)
        }
    }

    private companion object {
        val RESYNC_INTERVAL = 7.days
    }
}
