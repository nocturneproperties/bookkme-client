[← Operations](../README.md)

# Await demo business

`AwaitDemoBusiness()` → `GET /api/business/mine` until the sample business is there
· called from [Start demo](../authorization/start-demo.md)

The server fills a new demo account in two steps after it returns the tokens: it creates the sample business,
then turns its appointments on and books its week. The use case refreshes the businesses once a second, adopting
the server's dashboard selection, until the dashboard business exists **and** its appointments plugin is enabled.

It gives up after 10 seconds, a request that hangs included, and returns normally. A refresh that fails is
ignored and tried again a second later.

```mermaid
flowchart TD
    Start([invoke]) --> Limit[withTimeoutOrNull 10 s]
    Limit --> Refresh[runSuspendCatching RefreshBusinessInfo<br/>applyDashboardIdFromRemote = true<br/>GET /api/business/mine, failures ignored]
    Refresh --> Has{ObserveDashboardBusinessChanges.first<br/>a dashboard business?}
    Has -- no --> Delay[delay 1 s]
    Has -- yes --> Plugin{IsAppointmentsPluginEnabled.flow.first == true?<br/>plugin_prefs}
    Plugin -- no --> Delay
    Delay --> Refresh
    Plugin -- yes --> R([Unit])
    Limit -- 10 s passed --> R
```
