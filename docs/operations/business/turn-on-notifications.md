[← Operations](../README.md)

# Turn on notifications

`TurnOnNotifications()` → `GET /api/notifications/settings`, then `PUT /api/notifications/settings` when push or
booking notifications at work (`business.appointments`) are off
· called from `DashboardViewModel` (tap on the **Turn on notifications** setup step), the only place the app
asks for notifications

Asks for the system permission if it is not granted yet (`PermissionManager.requestPermission`, which shows the
system prompt only when the system still allows it). Once it is granted, turns on the push channel and
booking notifications at work through [Update notification settings](../settings/update-notification-settings.md),
which saves the result in Room, so [Observe notifications step](observe-notifications-step.md) re-emits `DONE`.
The backend creates every user's push channel turned off, so the permission alone sends nothing. The push
token is not uploaded here: the granted permission is a status change, so
[Sync push token with permission](sync-push-token-with-permission.md) uploads it.

On a tap, the ViewModel plays the success haptic when this completes. `PermissionDenied` shows nothing: the step
then reads "notifications are off", and the next tap opens the app's system settings instead.

```mermaid
flowchart TD
    Start([invoke]) --> St{"PermissionManager.status NOTIFICATIONS<br/>== GRANTED?"}
    St -- no --> Req["PermissionManager.requestPermission NOTIFICATIONS<br/>system prompt; Android 13+ also saves requested<br/>(notification_permission_prefs)"]
    Req --> G{granted?}
    G -- no --> PD([throw Error.PermissionDenied])
    St -- yes --> Ref
    G -- yes --> Ref["GetNotificationSettings.refresh<br/>GET /api/notifications/settings<br/>→ notification_settings"]
    Ref --> Has{push channel on and business.appointments?}
    Has -- no --> Upd["UpdateNotificationSettings<br/>PUSH_NOTIFICATIONS on, business.appointments = true<br/>PUT /api/notifications/settings → notification_settings"]
    Has -- yes --> R([Unit])
    Upd --> R
```
