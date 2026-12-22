[← Operations](../README.md)

# Get settings

`GetSettings()` → **local-first** · called from `SettingsDashboardViewModel`, `EditProfileViewModel` and `NotificationSettingsViewModel`
`GetSettings.flow()` → `Flow<Settings>`, **local only** · observed by `SettingsDashboardViewModel`

`flow()` combines the stored colour scheme with the `user_profile` row and maps both the way the chart shows. It emits
nothing until the profile is on the device. The Settings tab renders only what it emits, so a changed profile (a kept demo
account, for example) shows without opening the tab again, and calls `GetSettings()` when shown to fetch a missing profile.

```mermaid
flowchart TD
    Start([invoke]) --> P[UserProfileCRUD.get<br/>DB first, else GET /api/user/me]
    P --> C[GetColorScheme<br/>settings_prefs]
    C --> D{email domain is telegramundeliverable.org<br/>or its subdomain, trimmed, any case?}
    D -->|yes: Telegram placeholder, never emailed| U[isEmailDeliverable = false]
    D -->|no| M{domain is demoundeliverable.org<br/>or its subdomain?}
    M -->|yes: demo placeholder| W[isEmailDeliverable = false<br/>isDemo = true]
    M -->|no| V[isEmailDeliverable = true]
    W --> T
    U --> T[isTelegramAttached = profile.isTelegramAttached<br/>user_profile column, from telegramUserId != null]
    V --> T
    T --> R([Settings colorScheme, profile firstName, lastName, email,<br/>phone or empty, isEmailDeliverable, isTelegramAttached, isDemo])
```
