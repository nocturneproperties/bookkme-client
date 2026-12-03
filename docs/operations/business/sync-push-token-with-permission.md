[← Operations](../README.md)

# Sync push token with permission

`SyncPushTokenWithPermission()` → `Flow<Unit>`, network through
[Update notification token](../settings/update-notification-token.md)
· observed by `DashboardViewModel` for as long as the signed-in dashboard is shown (a background observer:
failures are only logged)

Keeps this device's push token on the backend in step with the system notification permission.
`PermissionManager.observeStatus(NOTIFICATIONS)` emits the status when observed and again whenever it changes,
re-checked each time the app comes back to the foreground (Android: the activity's `onResume`, iOS:
`UIApplicationDidBecomeActiveNotification`). Each emission runs `UpdateNotificationToken()`, which uploads the
stored token while notifications are allowed and removes it otherwise, and sends nothing when the backend
already holds that state for this device (its `notification_prefs` sync marker). So the emission on every
app start costs no request unless the token, the device or the permission changed since the last sync, or
that sync is 7 days old. So turning notifications off in the
system settings stops pushes to this phone only, and turning them on again (in the system settings or on the
setup step) registers the token again.

A failed sync is ignored and the flow keeps observing: the next permission change or
[background data fetch](../authorization/initial-app-data-fetch.md) syncs again.

```mermaid
flowchart TD
    Start([invoke]) --> Obs["PermissionManager.observeStatus NOTIFICATIONS<br/>on observe + every change (re-checked on foreground)"]
    Obs --> Sync["runSuspendCatching UpdateNotificationToken<br/>GRANTED: PUT token; otherwise: DELETE token"]
    Sync --> Emit([emit Unit, failure ignored])
    Emit --> Obs
```
