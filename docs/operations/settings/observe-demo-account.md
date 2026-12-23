[← Operations](../README.md)

# Observe demo account

`ObserveDemoAccount()` → `Flow<DemoAccount?>`, **local only**, cross-feature wrapper around
[Observe demo](../authorization/observe-demo.md)
· called from `SettingsDashboardViewModel`, `DemoBannerViewModel`, `DeleteAccountViewModel` and
`PersonalDataExportViewModel`

Gives the settings screens the two dates they show. `DemoAccount.daysLeft(today, timeZone)` counts calendar days up to
the day the demo ends, never below 0. The Settings row shows it for the whole demo and the strip above the Home tab
bar for its last 3 days; both count again when the app or the screen comes back.

Delete account and data export show an info note and offer to keep the account instead of their usual action: a demo is
erased on its own, and an export needs a passkey, which a demo does not have. The business data export does the same,
but reads `Business.isDemo` through `GetBusinesses.flow`.

```mermaid
flowchart TD
    Start([invoke]) --> O[ObserveDemo]
    O -- null --> N([emit null])
    O -- Demo --> R([emit DemoAccount endsAt, erasedAt])
```
