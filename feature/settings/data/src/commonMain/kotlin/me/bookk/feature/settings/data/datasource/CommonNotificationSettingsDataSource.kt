package me.bookk.feature.settings.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.delete
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.put
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.remove
import library.cache.api.set
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.NotificationSettingsDao
import me.bookk.feature.settings.data.mapping.toChannelEntities
import me.bookk.feature.settings.data.mapping.toDomain
import me.bookk.feature.settings.data.mapping.toEntity
import me.bookk.feature.settings.data.mapping.toUpdateRequestRemote
import me.bookk.feature.settings.data.remote.api.NotificationRouting.Api.Notifications.Settings
import me.bookk.feature.settings.data.remote.api.NotificationRouting.Api.Notifications.Token
import me.bookk.feature.settings.data.remote.model.DeviceRemote
import me.bookk.feature.settings.data.remote.model.NotificationSettingsRemote
import me.bookk.feature.settings.data.remote.model.UpdateTokenRequestRemote
import me.bookk.feature.settings.domain.api.entity.Device
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import me.bookk.feature.settings.domain.api.entity.SyncedNotificationToken
import me.bookk.feature.settings.domain.datasource.NotificationSettingsDataSource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class CommonNotificationSettingsDataSource(
    private val httpClient: HttpClient,
    private val notificationSettingsDao: NotificationSettingsDao,
    preferenceProvider: PreferenceProvider,
) : DataSource(),
    NotificationSettingsDataSource,
    LogOutAction {

    private val preferences = preferenceProvider.getEncrypted("notification_prefs")

    override suspend fun getNotificationSettings(): NotificationSettings = mapExceptions {
        httpClient.get(Settings())
            .body<NotificationSettingsRemote>()
            .toDomain()
    }

    override suspend fun updateNotificationSettings(
        settings: NotificationSettings,
    ): NotificationSettings = mapExceptions {
        httpClient.put(Settings()) {
            setBody(settings.toUpdateRequestRemote())
        }
            .body<NotificationSettingsRemote>()
            .toDomain()
    }

    override fun observeNotificationSettingsDBChanges(userId: Uuid): Flow<NotificationSettings?> =
        notificationSettingsDao.observeByUserId(userId)
            .map { it?.toDomain() }
            .mapErrors()

    override suspend fun saveNotificationSettingsInDB(settings: NotificationSettings) {
        mapExceptions {
            notificationSettingsDao.upsertWithChildren(
                settings = settings.toEntity(),
                channels = settings.toChannelEntities(),
            )
        }
    }

    override suspend fun updateNotificationToken(deviceUuid: String, token: String): Device =
        mapExceptions {
            httpClient.put(Token(deviceUuid = Uuid.parse(deviceUuid))) {
                setBody(UpdateTokenRequestRemote(token = token))
            }
                .body<DeviceRemote>()
                .toDomain()
        }

    override suspend fun removeNotificationToken(deviceUuid: String) {
        mapExceptions {
            httpClient.delete(Token(deviceUuid = Uuid.parse(deviceUuid)))
        }
    }

    override suspend fun saveNotificationToken(token: String) {
        mapExceptions {
            preferences.set(Key.notificationToken, token)
        }
    }

    override suspend fun getNotificationToken(): String? {
        return mapExceptions {
            preferences.get(Key.notificationToken)
        }
    }

    override suspend fun saveSyncedNotificationToken(synced: SyncedNotificationToken) {
        mapExceptions {
            preferences.set(Key.syncedToken, synced.token)
            preferences.set(Key.syncedAt, synced.syncedAt.toEpochMilliseconds())
            preferences.set(Key.syncedDeviceUuid, synced.deviceUuid)
        }
    }

    override suspend fun getSyncedNotificationToken(): SyncedNotificationToken? {
        return mapExceptions {
            val deviceUuid = preferences.get(Key.syncedDeviceUuid)
            val syncedAt = preferences.get(Key.syncedAt)
            if (deviceUuid != null && syncedAt != null) {
                SyncedNotificationToken(
                    deviceUuid = deviceUuid,
                    token = preferences.get(Key.syncedToken),
                    syncedAt = Instant.fromEpochMilliseconds(syncedAt),
                )
            } else {
                null
            }
        }
    }

    override suspend fun doOnLogOut() {
        notificationSettingsDao.clear()
        preferences.remove(Key.syncedDeviceUuid)
        preferences.remove(Key.syncedToken)
        preferences.remove(Key.syncedAt)
    }

    private object Key {
        val notificationToken = Preferences.Key<String>("notification_token")
        val syncedDeviceUuid = Preferences.Key<String>("synced_device_uuid")
        val syncedToken = Preferences.Key<String>("synced_token")
        val syncedAt = Preferences.Key<Long>("synced_at")
    }
}
