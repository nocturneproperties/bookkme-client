package me.bookk.feature.settings.domain.datasource

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.settings.domain.api.entity.Device
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import me.bookk.feature.settings.domain.api.entity.SyncedNotificationToken
import kotlin.uuid.Uuid

interface NotificationSettingsDataSource {
    suspend fun getNotificationSettings(): NotificationSettings

    suspend fun updateNotificationSettings(settings: NotificationSettings): NotificationSettings

    fun observeNotificationSettingsDBChanges(userId: Uuid): Flow<NotificationSettings?>

    suspend fun saveNotificationSettingsInDB(settings: NotificationSettings)

    suspend fun updateNotificationToken(deviceUuid: String, token: String): Device

    suspend fun removeNotificationToken(deviceUuid: String)

    suspend fun saveNotificationToken(token: String)

    suspend fun getNotificationToken(): String?

    suspend fun saveSyncedNotificationToken(synced: SyncedNotificationToken)

    suspend fun getSyncedNotificationToken(): SyncedNotificationToken?
}
