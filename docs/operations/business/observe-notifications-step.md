[← Operations](../README.md)

# Observe notifications step

`ObserveNotificationsStep()` → `Flow<NotificationsStep>`, **local only**
· composed into [Observe dashboard setup status](observe-dashboard-setup-status.md)

The state of the **Turn on notifications** setup step. It is per user, not per business: employees answer it
too. Push notifications reach the user only when three things are true: the system notification permission is
granted, the account's push channel is on and booking notifications at work (`business.appointments`) are on. The backend creates every
user's notification settings with all channels off, so a granted permission alone is not enough.

| State | When | Setup screen |
|---|---|---|
| `DONE` | permission `GRANTED`, push channel on and `business.appointments` | check, regular hint |
| `SKIPPED` | not `DONE`, and the user tapped Skip (`dashboard_setup_prefs`) | check, "turn them on later in Settings" |
| `TURNED_OFF` | permission `DENIED`: the system will not ask again | open, "notifications are off"; a tap opens the app's system settings |
| `TO_DO` | anything else: never asked, or granted with push or booking notifications at work off, or settings never loaded | open, regular hint; a tap runs [Turn on notifications](turn-on-notifications.md) |

`DONE` and `SKIPPED` answer the step (`NotificationsStep.isAnswered`).

The permission status comes from `PermissionManager.observeStatus(NOTIFICATIONS)`, which re-checks the system
whenever the app comes back to the foreground (Android: the activity's `onResume`; iOS:
`UIApplicationDidBecomeActiveNotification`), so a change made in the system settings, or the answer to the
system prompt, shows without a restart.

- **iOS**: `UNAuthorizationStatus` `NotDetermined` → `REQUESTABLE`, `Denied` → `DENIED`, anything else → `GRANTED`.
- **Android 13+**: granted → `GRANTED`; otherwise `DENIED` once the app has asked before (`requested` in
  `notification_permission_prefs`, set by every request), else `REQUESTABLE`.
- **Android 12 and below**: no runtime permission, always `GRANTED`.

```mermaid
flowchart TD
    Start([invoke]) --> Comb["combine<br/>PermissionManager.observeStatus NOTIFICATIONS<br/>GetNotificationSettings.flow (notification_settings)<br/>DashboardSetupDataSource.observeNotificationsStepSkipped (dashboard_setup_prefs)"]
    Comb --> On{"permission GRANTED and push channel on<br/>and business.appointments?"}
    On -- yes --> D([emit DONE])
    On -- no --> Sk{skipped?}
    Sk -- yes --> S([emit SKIPPED])
    Sk -- no --> Den{permission DENIED?}
    Den -- yes --> T([emit TURNED_OFF])
    Den -- no --> TD([emit TO_DO])
```
