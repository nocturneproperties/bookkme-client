[← Operations](../README.md)

# Update notification token

`UpdateNotificationToken(token)` / `UpdateNotificationToken()` → `PUT /api/notifications/{deviceUuid}/token`
while notifications are allowed, `DELETE /api/notifications/{deviceUuid}/token` otherwise
· `invoke(token)` is called from `library/notifications` `TokenBridge.updateInstallationId` when the platform
issues a push token. `invoke()` is called from [background data fetch](../authorization/initial-app-data-fetch.md),
from [Sync push token with permission](../business/sync-push-token-with-permission.md) on every change of the
notification permission, and from `NotificationSettingsViewModel` once push is switched on and the
notification permission is granted; there a failure is only logged.

Every issued token is saved as `notification_prefs.notification_token` before it is synced, and logout keeps
it. The backend creates the device row of each login without a token, so the no-argument overload syncs the
stored token again: after a failed sync, after logging in again and when push is switched on.

The token follows the system notification permission of this device (`PermissionManager.status`). Granted:
the token is uploaded. Anything else (turned off in the system settings, never asked, declined): the device's
token is removed on the backend, so pushes to this device stop while the user's other devices keep theirs. The
per-account push channel is left alone. The DELETE answers 204 also when the device had no token.

A sync sends nothing when the backend already holds what it would send. After each successful PUT or DELETE
the use case saves a `SyncedNotificationToken(deviceUuid, token, syncedAt)` marker in `notification_prefs`
(`synced_device_uuid`, `synced_token`, `synced_at`; the token is `null` after a DELETE, `syncedAt` comes from
the injected `Clock`) and skips the request while the saved marker has the same device UUID and token and is
less than 7 days old. So the app-start emission of
[Sync push token with permission](../business/sync-push-token-with-permission.md) and the background data
fetch cost no request unless the token, the device UUID or the permission changed. The weekly re-sync puts the
token back in case the backend dropped it on its own while the app's token stayed the same. A failed request saves no
marker, so the next sync tries again. Logout removes the marker (the token stays), because the next login's
device row starts without a token.

The use case is a Koin `single` and runs each sync under one `Mutex`, so the background data fetch and the
dashboard's permission observer, which both start right after sign-in, send one request between them: the
second one finds the marker the first one saved.

```mermaid
flowchart TD
    A([invoke token]) --> Save[notification_prefs: notification_token := token]
    Save --> Lock

    B([invoke]) --> Stored[notification_prefs.notification_token]
    Stored -- null --> Noop([Unit])
    Stored -- token --> Lock

    Lock[[Mutex.withLock]] --> Dev[DeviceDataSource.getOrCreateDeviceUUID]
    Dev --> Perm{"PermissionManager.status NOTIFICATIONS<br/>== GRANTED?"}
    Perm -- yes --> WantUp["wanted := deviceUuid, token, Clock.now"]
    Perm -- no --> WantDel["wanted := deviceUuid, null, Clock.now"]
    WantUp & WantDel --> Marker{"NotificationSettingsDataSource.getSyncedNotificationToken<br/>notification_prefs synced_device_uuid + synced_token + synced_at<br/>same device and token, synced less than 7 days ago?"}
    Marker -- yes --> Skip([Unit, no request])
    Marker -- "no / never synced / 7 days old" --> Which{wanted token?}
    Which -- token --> Put[NotificationSettingsDataSource.updateNotificationToken<br/>PUT /api/notifications/deviceUuid/token]
    Which -- null --> Del[NotificationSettingsDataSource.removeNotificationToken<br/>DELETE /api/notifications/deviceUuid/token]
    Put -- 2xx --> Mark[NotificationSettingsDataSource.saveSyncedNotificationToken wanted<br/>notification_prefs: synced_token, synced_at, synced_device_uuid]
    Del -- 204 --> Mark
    Mark --> R([Unit])
    Put -- error --> EX([rethrow, marker unchanged])
    Del -- error --> EX
```
